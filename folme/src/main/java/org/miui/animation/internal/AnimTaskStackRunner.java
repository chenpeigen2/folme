package org.miui.animation.internal;

import android.os.Trace;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import org.miui.animation.IAnimTarget;
import org.miui.animation.ValueTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.physics.EquilibriumChecker;
import org.miui.animation.property.ColorProperty;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.styles.ForegroundColorStyle;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;

class AnimTaskStackRunner {

    static int INIT_RESULT_CODE_SUCCESS = 0;
    static int INIT_RESULT_CODE_FAILED = 1;
    static int INIT_RESULT_CODE_VALUE_INVALID = 2;
    private final static String SECTION_TAG = "Folme.TaskRunner_doFrame";

    static final ThreadLocal<AnimData> animDataLocal = new ThreadLocal<>();
    static final ThreadLocal<List<UpdateInfo>> tempTaskUpdateList = new ThreadLocal<List<UpdateInfo>>() {
        @Nullable
        @Override
        protected List<UpdateInfo> initialValue() {
            return new ArrayList<>();
        }
    };

    // delta 单位:秒
    static void doAnimationFrame(AnimTask taskStack,
                                 long totalTNanos, long deltaTNanos,
                                 int frameCount, double delta,
                                 boolean updateTarget) {
        AnimScheduler scheduler = taskStack.scheduler;
        AnimData data = CommonUtils.getLocal(animDataLocal, AnimData.class);
        data.logEnabled = LogUtils.isLogDetailEnable() || LogUtils.isLogFrameEnable();
        if (data.logEnabled) {
            String name = SECTION_TAG + " " + Thread.currentThread().getId();
            Trace.beginSection(name);
        }
        List<UpdateInfo> updateList = tempTaskUpdateList.get();
        if (data.logEnabled) {
            LogUtils.logThread(CommonUtils.TAG, "↓---- TaskRunner.run start");
        }
        // 在一帧中遍历所有task，进行setup start update(含end和cancel)的计算
        int taskCount = 0;
        AnimTask head = taskStack;
        while (head != null) {
            taskCount++;
            AnimStats animStats = head.animStats;
            TransitionInfo info = head.info;
            IAnimTarget target = info.target;
            animStats.prepareOnFrameStart();
            boolean needSetup = animStats.isNeedSetup();
            int animCount = head.getAnimCount();
            updateList.clear();
            updateList.addAll(info.updateList);
            boolean ignoreThreadCheck = false;
            for (int idx = head.startPos, n = idx + animCount; idx < n; idx++) {
                // 遍历task中每个UpdateInfo
                UpdateInfo update = updateList.get(idx);
                if (update == null) {
                    continue;
                }
                if (data.logEnabled) {
                    LogUtils.logThread(CommonUtils.TAG,"------ data-start: info.id=" + info.id
                            + " startImmediately=" + info.config.startImmediately
                            + String.format(", p='%s'",update.property.getName())
                            + " update.op=" + update.animInfo.op + ", " + animStats);
                }
                AnimSpecialConfig sc = info.config.getSpecialConfig(update.property.getName());
                // 从当前的updateInfo和task中更新信息到AnimData，用于参与后续的setup/start/update计算
                data.from(update, info.config, sc);
                if (needSetup) {
                    setup(animStats, data, target, info.config, sc, totalTNanos, deltaTNanos, info.key);
                    // setup 后 data.op 变为 OP_START
                    if (data.logEnabled) {
                        printSetupLog(data, target, info, animStats);
                    }
                } else if (data.op == AnimTask.OP_REUSE) {
                    reuse(animStats, data, target, info.config, sc, totalTNanos, deltaTNanos);
                    // reuse 后 data.op 变为 OP_START
                    if (data.logEnabled) {
                        LogUtils.logThread(CommonUtils.TAG, "++++++ data.reuse info.id=" + info.id
                                + String.format(", p='%s'",update.property.getName()) + " stats=" + animStats);
                    }
                }
                if (data.op == AnimTask.OP_START) {
                    start(animStats, data, target, totalTNanos, deltaTNanos, info);
                    // start后data.op可能变为 OP_UPDATE, OP_FAILED
                    update.animInfo.tintMode = data.tintMode;
                    if (update.property == ViewPropertyExt.FOREGROUND) {
                        ForegroundColorStyle.start(target, data.tintMode);
                    }
                    // start 如果失败，也需要进行完整的回调，比如当 startValue == targetValue 时
                    if (data.op == AnimTask.OP_FAILED) {
                        if (!info.hasSendNotifyStart) {
                            // 将回调逻辑放在scheduler的执行序列中，保证到多线程调度时，onStart一定会在update逻辑前执行，直接给targetHandler执行则不能保证时序
                            // 当从 PredictTask 执行时，没有scheduler，不需要通知回调
                            if (scheduler != null) {
                                scheduler.executeNotifyTransitionBegin(info);
                            }
                        }
                    }
                }
                if (data.op == AnimTask.OP_UPDATE) {
                    // 如果一个正在动画的属性被新的 transition 使用，
                    // 那么这个属性的 updateInfo 不会再经过 OP_START 阶段
                    // 所以需要在 OP_UPDATE 的流程中进行 onStart 回调
                    if (!info.hasSendNotifyStart) {
                        // 将回调逻辑放在scheduler的执行序列中，保证到多线程调度时，onStart一定会在update逻辑前执行，直接给targetHandler执行则不能保证时序
                        // 当从 PredictTask 执行时，没有scheduler，不需要通知回调
                        if (scheduler != null) {
                            scheduler.executeNotifyTransitionBegin(info);
                        }
                    }
                    if (data.velocity == 0 && info.config.startImmediately) {
                        data.justStart = false;
                    }
                    if (data.logEnabled) {
                        LogUtils.logThread(
                                CommonUtils.TAG,
                                "++++++ data.update start data.justStart="
                                + data.justStart);
                    }
                    update(animStats, data, target, totalTNanos, deltaTNanos, delta, frameCount, info);
                    // update 后 data.op 可能变为 OP_END
                    if (data.justEnd && data.property == ViewPropertyExt.FOREGROUND) {
                        ForegroundColorStyle.end(target, update);
                    }
                    if (LogUtils.isLogDesignEnable()) {
                        Log.i(CommonUtils.D_TAG, String.format("update anim:{name:\"%s\", %s:%.10f }",
                                info.to.getAlias(),
                                update.property.getName(),
                                data.value
                                ));
                    }
                    // updateAnim后，如果计算判断出动画结束，则data.op会变为OP_END
                }
                // 将处理后的data更新至updateInfo中
                data.to(update);
                if (data.logEnabled) {
                    LogUtils.logThread(CommonUtils.TAG, "------ data-end: info.id=" + info.id
                            + String.format(", p='%s'",update.property.getName())
                            + " update.op=" + update.animInfo.op + ", " + animStats);
                }
                if (updateTarget && AnimValueUtils.isValid(data.value)) {
                    // 在更新完update信息后及时向target更新ui数据
                    if (target instanceof ValueTarget && !head.runInMainThread) {
                        // ValueTarget 在比如爆炸动画的多线程高负荷运算中，不需要调度到创建target的线程去修改值，
                        // 否则会引起严重的动画卡顿
                        ignoreThreadCheck = true;
                    }
                    update.setTargetValue(target, ignoreThreadCheck);
                }
            }
            head = head.remove();
        }
        if (data.logEnabled) {
            LogUtils.logThread(CommonUtils.TAG, "↑---- TaskRunner.run finish taskCount=" + taskCount);
            Trace.endSection();
        }
    }

    static void setup(AnimStats animStats,
                      AnimData data,
                      IAnimTarget target,
                      AnimConfig configFromInfo,
                      AnimSpecialConfig sc, long totalTNanos, long deltaTNanos,
                      Object infoKeyForLog) {
        double value = data.startValue;
        if (value == Double.MAX_VALUE || value == Float.MAX_VALUE || value == Integer.MAX_VALUE) {
            double startValue = data.startValue;
            data.startValue = AnimValueUtils.getValue(target, data.property, startValue);
        }
        data.initTime = totalTNanos - deltaTNanos;
        //animStats finishSetup
        animStats.startedCount++;
        if (data.op != AnimTask.OP_UPDATE || data.delay > 0) {
            data.setOp(AnimTask.OP_START);
            float fromSpeed = AnimConfigUtils.getFromSpeed(configFromInfo, sc);
            if (fromSpeed != Float.MAX_VALUE) {
                data.velocity = fromSpeed;
            }
            if (data.logEnabled) {
                LogUtils.logThread(CommonUtils.TAG, "++++++ data.setup path0");
            }
        } else {
            // data.op == AnimTask.OP_UPDATE && data.delay == 0
            data.startTime = totalTNanos - deltaTNanos;
            data.delay = 0;
            // animStats finishStart
            animStats.prepareCount--;
            setStartData(data);
            if (data.logEnabled) {
                LogUtils.logThread(CommonUtils.TAG, "++++++ data.setup path1");
                printSetupInUpdateLog(data, target, infoKeyForLog);
            }
        }
    }

    static void reuse(AnimStats animStats, AnimData data,
                      IAnimTarget target,
                      AnimConfig configFromInfo,
                      AnimSpecialConfig sc, long totalTNanos, long deltaTNanos) {
        if (AnimValueUtils.isInvalid(data.startValue)) {
            double startValue = data.startValue;
            data.startValue = AnimValueUtils.getValue(target, data.property, startValue);
        }
        data.initTime = totalTNanos - deltaTNanos;
        data.setOp(AnimTask.OP_START);
        if (animStats.failCount > 0) {
            animStats.failCount--;
        }
        float fromSpeed = AnimConfigUtils.getFromSpeed(configFromInfo, sc);
        if (fromSpeed != Float.MAX_VALUE) {
            data.velocity = fromSpeed;
        }
    }

    static void start(AnimStats animStats,
                      AnimData data,
                      IAnimTarget target,
                      long totalTNanos, long deltaTNanos,
                      TransitionInfo info) {
        if (data.delay > 0) {
            if (data.logEnabled) {
                printDelayTaskLog(data, info.key, totalTNanos);
            }
            if (info.currentTime < info.startTime + data.delay * FolmeCore.NANOS_TO_MS) {
                return;
            } else {
                double startValue = AnimValueUtils.getValue(target,
                        data.property, Double.MAX_VALUE);
                if (startValue != Double.MAX_VALUE) {
                    data.startValue = startValue;
                }
                if (data.logEnabled) {
                    LogUtils.logThread(CommonUtils.TAG, "+++++ data.delay-start: time's up",
                            "info.id=" + info.id,
                            String.format("p='%s'", data.property.getName())
                    );
                }
            }
        }
        // animStats finishStart
        animStats.prepareCount--;
        // do data.setOp(AnimTask.OP_UPDATE) if initTask success
        int initResultCode = initTask(target, data, totalTNanos, deltaTNanos);
        if (initResultCode != INIT_RESULT_CODE_SUCCESS) {
            // 初始化失败
            finishProperty(animStats, data);
            if (data.logEnabled) {
                if (initResultCode == INIT_RESULT_CODE_FAILED) {
                    printSetValueFailedLog(data, info.key);
                } else if (initResultCode == INIT_RESULT_CODE_VALUE_INVALID) {
                    printValueInvalidFailedLog(data, info.key);
                }
            }
            return;
        }
        setStartData(data);
        if (data.logEnabled) {
            printStartFinishLog(data, target, info.key);
        }
    }

    // delta 单位:秒
    private static void update(AnimStats animStats,
                               AnimData data,
                               IAnimTarget target,
                               long totalTNanos, long deltaNanos,
                               double delta, int frameCount,
                               TransitionInfo infoForLog) {
        if (data.velocity == 0 && data.justStart) {
            delta = 0;
        } else {
            data.frameCount++;
        }
        animStats.updateCount++;
        data.frameInterval = delta;
        if (data.property == ViewPropertyExt.FOREGROUND
                || data.property == ViewPropertyExt.BACKGROUND
                || data.property instanceof ColorProperty) {
            FolmeCore.doAnimationFrame(target, true, data, totalTNanos, delta, frameCount);
        } else {
            FolmeCore.doAnimationFrame(target, false, data, totalTNanos, delta, frameCount);
            if (data.logEnabled) {
                LogUtils.logThread(
                        CommonUtils.TAG,
                        "------ data.update doAnimationFrame: info.id=" + infoForLog.id,
                        String.format("p='%s'", data.property.getName()),
                        "value=" + data.value,
                        "velocity=" + data.velocity
                );
            }
        }
        if (data.justStart) {
            data.justStart = false;
        }
        if (data.op == AnimTask.OP_END) {
            data.justEnd = true;
            animStats.endCount++;
        }
        if (data.logEnabled) {
            printUpdateAnimLog(data, target, infoForLog, delta);
        }
    }

    private static void setStartData(AnimData data) {
        data.progress = 0;
        data.reset();
    }

    /**
     * 初始化一个AnimTask的相关对象
     * @param data
     * @param totalTNanos
     * @param deltaTNanos
     * @return resultCode 0 means success, 1 means setValues failed, 2 means value is invalid
     */
    private static int initTask(IAnimTarget target, AnimData data,
                                long totalTNanos, long deltaTNanos) {

        if (data.property instanceof ViewPropertyExt.ForegroundProperty) {
            if (!ForegroundColorStyle.isValid(target, data)) {
                data.value = data.targetValue;
                data.progress = 1.0;
                return INIT_RESULT_CODE_FAILED;
            }
        }
        if (!setValues(data)) {
            return INIT_RESULT_CODE_FAILED;
        }
        if (isValueInvalid(data)) {
            data.reset();
            data.value = data.startValue;
            return INIT_RESULT_CODE_VALUE_INVALID;
        }
        data.startTime = totalTNanos - deltaTNanos;
        data.frameCount = 0;
        data.setOp(AnimTask.OP_UPDATE);
        return INIT_RESULT_CODE_SUCCESS;
    }

    private static boolean setValues(AnimData data) {
        if (AnimValueUtils.isValid(data.value)) {
            if (AnimValueUtils.isInvalid(data.startValue)) {
                data.startValue = data.value;
            }
            return true;
        } else if (AnimValueUtils.isValid(data.startValue)) {
            data.value = data.startValue;
            return true;
        }
        return false;
    }

    private static void finishProperty(AnimStats animStats, AnimData data) {
        data.setOp(AnimTask.OP_FAILED);
        animStats.failCount++;
    }

    private static boolean isValueInvalid(AnimData data) {
        return data.startValue == data.targetValue
                && Math.abs(data.velocity) < EquilibriumChecker.VELOCITY_THRESHOLD_MULTIPLIER;
    }

    private static void printDelayTaskLog(AnimData data, Object infoKeyForLog, long totalTNanos) {
        LogUtils.logThread(CommonUtils.TAG, "++++++ data.start:check delay",
                "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(),
                String.format("p='%s'", data.property.getName()),
                "delay=" + data.delay,
                "op=" + data.op,
                "initTime=" + data.initTime,
                "totalT_ms=" + totalTNanos * 1.0 / FolmeCore.NANOS_TO_MS
        );
    }

    private static void printSetValueFailedLog(AnimData data, Object infoKeyForLog) {
        LogUtils.logThread(CommonUtils.TAG,
                "++++++ data.start:setValueFailed, break",
                String.format("p='%s'", data.property.getName()),
                "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(),
                "op=" + data.op,
                "value=" + data.value,
                "start-v=" + data.startValue,
                "target-v= " + data.targetValue
        );
    }

    private static void printValueInvalidFailedLog(AnimData data, Object infoKeyForLog) {
        LogUtils.logThread(
                CommonUtils.TAG,
                "++++++ data.start:valueInvalidFailedLog, start-v equal target-v, so break",
                String.format("p='%s'", data.property.getName()),
                "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(),
                "op=" + data.op,
                "value=" + data.value,
                "start-v=" + data.startValue,
                "target-v=" + data.targetValue,
                "velocity=" + data.velocity
        );
    }

    private static void printStartFinishLog(AnimData data, IAnimTarget target, Object infoKeyForLog) {
        LogUtils.logThread(CommonUtils.TAG,
                "++++++ data.start:finish",
                String.format("p='%s'", data.property.getName()),
                "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(),
                "op=" + data.op,
                "value=" + data.value,
                "start-v=" + data.startValue,
                "target-v=" + data.targetValue,
                "progress=" + data.progress,
                "ease=" + data.ease,
                "delay=" + data.delay,
                "velocity=" + data.velocity,
                "target=" + target
        );
    }

    private static void printSetupLog(AnimData data, IAnimTarget target, TransitionInfo info, AnimStats animStats) {
        LogUtils.logThread(
                CommonUtils.TAG,
                "++++++ data.setup: info.id=" + info.id,
                String.format("p='%s'", data.property.getName()),
                "tag=" + info.key + "@" + info.key.hashCode(),
                "value=" + data.value,
                "start-v=" + data.startValue,
                "target-v=" + data.targetValue,
                "progress=" + data.progress,
                "animStats=" + animStats,
                "ease=" + data.ease,
                "velocity=" + data.velocity,
                "delay=" + data.delay,
                "op=" + data.op,
                "target=" + target
        );
    }

    private static void printSetupInUpdateLog(AnimData data, IAnimTarget target, Object infoKeyForLog) {
        LogUtils.logThread(
                CommonUtils.TAG,
                "++++++ data.setup when op is update and no delay: " + String.format("p='%s'", data.property.getName()),
                "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(),
                "value=" + data.value,
                "start-v=" + data.startValue,
                "target-v=" + data.targetValue,
                "target=" + target,
                "ease=" + data.ease,
                "progress=" + data.progress,
                "velocity=" + data.velocity,
                "delay=" + data.delay,
                "op=" + data.op
        );
    }

    private static void printUpdateAnimLog(AnimData data,
                                           IAnimTarget target,
                                           TransitionInfo infoForLog,
                                           double delta) {
        LogUtils.logThread(
                CommonUtils.TAG,
                "------ data.update: info.id=" + infoForLog.id,
                String.format("p='%s'", data.property.getName()),
                "tag=" + infoForLog.key + "@" + infoForLog.key.hashCode(),
                "op=" + data.op,
                "frame=" + data.frameCount,
                "value=" + data.value,
                "start-v=" + data.startValue,
                "target-v=" + data.targetValue,
                "value_hex=" + Integer.toHexString((int) data.value),
                "delta_s=" + delta,
                "interval=" + data.frameInterval,
                "progress=" + data.progress,
                "target=" + target,
                "justEnd=" + data.justEnd,
                "init-t=" + data.initTime,
                "start-t=" + data.startTime,
                "velocity=" + data.velocity
        );
    }
}

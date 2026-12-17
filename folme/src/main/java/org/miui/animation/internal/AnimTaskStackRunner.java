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
import org.miui.animation.property.ColorProperty;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.styles.ForegroundColorStyle;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;

/* loaded from: C:\Users\peigen1.chen\.gemini\antigravity-cli\brain\10a6833f-7b0e-4b3c-b709-a2ee2ef15592\scratch\dex\classes2.dex */
class AnimTaskStackRunner {
    static int INIT_RESULT_CODE_FAILED = 1;
    static int INIT_RESULT_CODE_SUCCESS = 0;
    static int INIT_RESULT_CODE_VALUE_INVALID = 2;
    private static final String SECTION_TAG = "Folme.TaskRunner_doFrame";
    static final ThreadLocal<AnimData> animDataLocal = new ThreadLocal<>();
    static final ThreadLocal<List<UpdateInfo>> tempTaskUpdateList = new ThreadLocal<List<UpdateInfo>>() { // from class: org.miui.animation.internal.AnimTaskStackRunner.1
        @Override // java.lang.ThreadLocal
        @Nullable
        public List<UpdateInfo> initialValue() {
            return new ArrayList();
        }
    };

    /* JADX WARN: Removed duplicated region for block: B:89:0x01f8  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void doAnimationFrame(AnimTask taskStack,
                                 long totalTNanos, long deltaTNanos,
                                 int frameCount, double delta,
                                 boolean updateTarget) {
        AnimScheduler scheduler = taskStack.scheduler;
        AnimData data = (AnimData) CommonUtils.getLocal(scheduler != null ? scheduler.mEngine.getObjPool() : null, animDataLocal, AnimData.class);
        data.logEnabled = LogUtils.isLogDetailEnable() || LogUtils.isLogFrameEnable();
        if (data.logEnabled) {
            Trace.beginSection(SECTION_TAG + " " + Thread.currentThread().getId());
        }
        List<UpdateInfo> updateList = tempTaskUpdateList.get();
        if (data.logEnabled) {
            LogUtils.logThread(CommonUtils.TAG, "---- TaskRunner.run start");
        }
        int taskCount = 0;
        AnimTask head = taskStack;
        while (head != null) {
            taskCount++;
            AnimTask next = head.remove();
            try {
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
                    UpdateInfo update = updateList.get(idx);
                    if (update == null) {
                        continue;
                    }
                    if (data.logEnabled) {
                        LogUtils.logThread(CommonUtils.TAG, "------ data-start: info.id=" + info.id
                                + " startImmediately=" + info.config.startImmediately
                                + String.format(", p='%s'", update.property.getName())
                                + " update.op=" + update.animInfo.op + ", " + animStats);
                    }
                    AnimSpecialConfig sc = info.config.getSpecialConfig(update.property.getName());
                    data.from(update, info.config, sc);
                    if (needSetup) {
                        setup(animStats, data, target, info.config, sc, totalTNanos, deltaTNanos, info.key);
                        if (data.logEnabled) {
                            printSetupLog(data, target, info, animStats);
                        }
                    } else if (data.op == AnimTask.OP_START) {
                        reuse(animStats, data, target, info.config, sc, totalTNanos, deltaTNanos);
                    }
                    if (data.op == AnimTask.OP_START) {
                        start(animStats, data, target, totalTNanos, deltaTNanos, info);
                        update.animInfo.tintMode = data.tintMode;
                        if (update.property == ViewPropertyExt.FOREGROUND) {
                            ForegroundColorStyle.start(target, data.tintMode);
                        }
                        if (data.op == AnimTask.OP_FAILED && !info.hasSendNotifyStart && scheduler != null) {
                            scheduler.executeNotifyTransitionBegin(info);
                        }
                    }
                    if (data.op == AnimTask.OP_UPDATE) {
                        if (!info.hasSendNotifyStart && scheduler != null) {
                            scheduler.executeNotifyTransitionBegin(info);
                        }
                        if (data.velocity == 0 && info.config.startImmediately) {
                            data.justStart = false;
                        }
                        if (data.logEnabled) {
                            LogUtils.logThread(CommonUtils.TAG, "++++++ data.update start data.justStart=" + data.justStart);
                        }
                        update(animStats, data, target, totalTNanos, deltaTNanos, delta, frameCount, info);
                        if (data.justEnd) {
                            if (info.config.isFocusPropertyForComplete(update.property)) {
                                animStats.focusEndCount++;
                            }
                            if (data.property == ViewPropertyExt.FOREGROUND) {
                                ForegroundColorStyle.end(target, update);
                            }
                        }
                        if (LogUtils.isLogDesignEnable()) {
                            Log.i(CommonUtils.D_TAG, String.format("update anim:{name:\"%s\", %s:%.10f, %s }",
                                    info.to.getAlias(),
                                    update.property.getName(),
                                    data.value,
                                    Integer.toHexString((int) data.value)));
                        }
                    }
                    data.to(update);
                    if (data.logEnabled) {
                        LogUtils.logThread(CommonUtils.TAG, "------ data-end: info.id=" + info.id
                                + String.format(", p='%s'", update.property.getName())
                                + " update.op=" + update.animInfo.op + ", " + animStats);
                    }
                    if (updateTarget && AnimValueUtils.isValid(data.value)) {
                        if (target instanceof ValueTarget && !head.runInMainThread) {
                            ignoreThreadCheck = true;
                        }
                        update.setTargetValue(target, ignoreThreadCheck);
                    }
                }
            } catch (Exception e) {
                LogUtils.logThread(CommonUtils.TAG, "---- AnimTaskStackRunner.doAnimationFrame task:" + head + " failed: " + Log.getStackTraceString(e));
            }
            head = next;
        }
        updateList.clear();
        if (data.logEnabled) {
            LogUtils.logThread(CommonUtils.TAG, "---- TaskRunner.run end, taskCount=" + taskCount);
            Trace.endSection();
        }
    }


    public static void setup(AnimStats animStats, AnimData animData, IAnimTarget iAnimTarget, AnimConfig animConfig, AnimSpecialConfig animSpecialConfig, long totalTNanos, long deltaTNanos, Object infoKeyForLog) {
        double d = animData.startValue;
        if (d == Double.MAX_VALUE || d == 3.4028234663852886E38d || d == 2.147483647E9d) {
            animData.startValue = AnimValueUtils.getValue(iAnimTarget, animData.property, d);
        }
        long j3 = totalTNanos - deltaTNanos;
        animData.initTime = j3;
        animStats.startedCount++;
        if (animData.op != 2 || animData.delay > 0) {
            animData.setOp((byte) 1);
            float fromSpeed = AnimConfigUtils.getFromSpeed(animConfig, animSpecialConfig);
            if (fromSpeed != Float.MAX_VALUE) {
                animData.velocity = fromSpeed;
            }
            if (animData.logEnabled) {
                LogUtils.logThread("miuix_anim", "++++++ data.setup path0");
                return;
            }
            return;
        }
        animData.startTime = j3;
        animData.delay = 0L;
        float fromSpeed2 = AnimConfigUtils.getFromSpeed(animConfig, animSpecialConfig);
        if (fromSpeed2 != Float.MAX_VALUE) {
            animData.velocity = fromSpeed2;
        }
        animStats.prepareCount--;
        setStartData(animData);
        if (animData.logEnabled) {
            LogUtils.logThread("miuix_anim", "++++++ data.setup path1");
            printSetupInUpdateLog(animData, iAnimTarget, infoKeyForLog);
        }
    }

    public static void reuse(AnimStats animStats, AnimData animData, IAnimTarget iAnimTarget, AnimConfig animConfig, AnimSpecialConfig animSpecialConfig, long totalTNanos, long deltaTNanos) {
        if (AnimValueUtils.isInvalid(animData.startValue)) {
            animData.startValue = AnimValueUtils.getValue(iAnimTarget, animData.property, animData.startValue);
        }
        animData.initTime = totalTNanos - deltaTNanos;
        animData.setOp((byte) 1);
        int i = animStats.failCount;
        if (i > 0) {
            animStats.failCount = i - 1;
        }
        if (animStats.focusEndCount > 0 && animConfig.isFocusPropertyForComplete(animData.property)) {
            animStats.focusEndCount--;
        }
        float fromSpeed = AnimConfigUtils.getFromSpeed(animConfig, animSpecialConfig);
        if (fromSpeed != Float.MAX_VALUE) {
            animData.velocity = fromSpeed;
        }
    }

    public static void start(AnimStats animStats, AnimData animData, IAnimTarget iAnimTarget, long totalTNanos, long deltaTNanos, TransitionInfo transitionInfo) {
        long j3;
        if (animData.delay > 0) {
            if (animData.logEnabled) {
                j3 = totalTNanos;
                printDelayTaskLog(animData, transitionInfo.key, j3);
            } else {
                j3 = totalTNanos;
            }
            if (transitionInfo.currentTime < transitionInfo.startTime + (animData.delay * 1000000)) {
                return;
            }
            double value = AnimValueUtils.getValue(iAnimTarget, animData.property, Double.MAX_VALUE);
            if (value != Double.MAX_VALUE) {
                animData.startValue = value;
            }
            if (animData.logEnabled) {
                LogUtils.logThread("miuix_anim", "+++++ data.delay-start: time's up", "info.id=" + transitionInfo.id, String.format("p='%s'", animData.property.getName()));
            }
        } else {
            j3 = totalTNanos;
        }
        animStats.prepareCount--;
        int iInitTask = initTask(iAnimTarget, animData, j3, deltaTNanos);
        if (iInitTask != INIT_RESULT_CODE_SUCCESS) {
            finishProperty(animStats, animData);
            if (animData.logEnabled) {
                if (iInitTask == INIT_RESULT_CODE_FAILED) {
                    printSetValueFailedLog(animData, transitionInfo.key);
                    return;
                } else {
                    if (iInitTask == INIT_RESULT_CODE_VALUE_INVALID) {
                        printValueInvalidFailedLog(animData, transitionInfo.key);
                        return;
                    }
                    return;
                }
            }
            return;
        }
        setStartData(animData);
        if (animData.logEnabled) {
            printStartFinishLog(animData, iAnimTarget, transitionInfo.key);
        }
    }

    private static void update(AnimStats animStats, AnimData animData, IAnimTarget iAnimTarget, long totalTNanos, long deltaNanos, double delta, int i, TransitionInfo transitionInfo) {
        double d2;
        if (animData.velocity == 0.0d && animData.justStart) {
            d2 = 0.0d;
        } else {
            animData.frameCount++;
            d2 = delta;
        }
        animStats.updateCount++;
        animData.frameInterval = d2;
        animData.duration += d2;
        FloatProperty floatProperty = animData.property;
        if (floatProperty == ViewPropertyExt.FOREGROUND || floatProperty == ViewPropertyExt.BACKGROUND || (floatProperty instanceof ColorProperty)) {
            FolmeCore.doAnimationFrame(iAnimTarget, true, animData, totalTNanos, d2, i);
        } else {
            FolmeCore.doAnimationFrame(iAnimTarget, false, animData, totalTNanos, d2, i);
            if (animData.logEnabled) {
                LogUtils.logThread("miuix_anim", "------ data.update doAnimationFrame: info.id=" + transitionInfo.id, String.format("p='%s'", animData.property.getName()), "value=" + animData.value, "velocity=" + animData.velocity);
            }
        }
        if (animData.justStart) {
            animData.justStart = false;
        }
        if (animData.op == 3) {
            animData.justEnd = true;
            animStats.endCount++;
        }
        if (animData.logEnabled) {
            printUpdateAnimLog(animData, iAnimTarget, transitionInfo, d2);
        }
    }

    private static void setStartData(AnimData animData) {
        animData.progress = 0.0d;
        animData.reset();
    }

    private static int initTask(IAnimTarget iAnimTarget, AnimData animData, long totalTNanos, long deltaTNanos) {
        if ((animData.property instanceof ViewPropertyExt.ForegroundProperty) && !ForegroundColorStyle.isValid(iAnimTarget, animData)) {
            animData.value = animData.targetValue;
            animData.progress = 1.0d;
            return INIT_RESULT_CODE_FAILED;
        }
        if (!setValues(animData)) {
            return INIT_RESULT_CODE_FAILED;
        }
        if (isValueInvalid(animData)) {
            animData.reset();
            animData.value = animData.startValue;
            return INIT_RESULT_CODE_VALUE_INVALID;
        }
        animData.startTime = totalTNanos - deltaTNanos;
        animData.frameCount = 0;
        animData.setOp((byte) 2);
        return INIT_RESULT_CODE_SUCCESS;
    }

    private static boolean setValues(AnimData animData) {
        if (AnimValueUtils.isValid(animData.value)) {
            if (AnimValueUtils.isInvalid(animData.startValue)) {
                animData.startValue = animData.value;
            }
            return true;
        }
        if (!AnimValueUtils.isValid(animData.startValue)) {
            return false;
        }
        animData.value = animData.startValue;
        return true;
    }

    private static void finishProperty(AnimStats animStats, AnimData animData) {
        animData.setOp((byte) 5);
        animStats.failCount++;
    }

    private static boolean isValueInvalid(AnimData animData) {
        return animData.startValue == animData.targetValue && Math.abs(animData.velocity) < 16.66666603088379d;
    }

    private static void printDelayTaskLog(AnimData animData, Object infoKeyForLog, long totalTNanos) {
        LogUtils.logThread("miuix_anim", "++++++ data.start:check delay", "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(), String.format("p='%s'", animData.property.getName()), "delay=" + animData.delay, "op=" + ((int) animData.op), "initTime=" + animData.initTime, "totalT_ms=" + ((totalTNanos * 1.0d) / 1000000.0d));
    }

    private static void printSetValueFailedLog(AnimData animData, Object infoKeyForLog) {
        LogUtils.logThread("miuix_anim", "++++++ data.start:setValueFailed, break", String.format("p='%s'", animData.property.getName()), "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(), "op=" + ((int) animData.op), "value=" + animData.value, "start-v=" + animData.startValue, "target-v= " + animData.targetValue);
    }

    private static void printValueInvalidFailedLog(AnimData animData, Object infoKeyForLog) {
        LogUtils.logThread("miuix_anim", "++++++ data.start:valueInvalidFailedLog, start-v equal target-v, so break", String.format("p='%s'", animData.property.getName()), "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(), "op=" + ((int) animData.op), "value=" + animData.value, "start-v=" + animData.startValue, "target-v=" + animData.targetValue, "velocity=" + animData.velocity);
    }

    private static void printStartFinishLog(AnimData animData, IAnimTarget iAnimTarget, Object infoKeyForLog) {
        LogUtils.logThread("miuix_anim", "++++++ data.start:finish", String.format("p='%s'", animData.property.getName()), "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(), "op=" + ((int) animData.op), "value=" + animData.value, "start-v=" + animData.startValue, "target-v=" + animData.targetValue, "progress=" + animData.progress, "ease=" + animData.ease, "delay=" + animData.delay, "velocity=" + animData.velocity, "target=" + iAnimTarget);
    }

    private static void printSetupLog(AnimData animData, IAnimTarget iAnimTarget, TransitionInfo transitionInfo, AnimStats animStats) {
        LogUtils.logThread("miuix_anim", "++++++ data.setup: info.id=" + transitionInfo.id, String.format("p='%s'", animData.property.getName()), "tag=" + transitionInfo.key + "@" + transitionInfo.key.hashCode(), "value=" + animData.value, "start-v=" + animData.startValue, "target-v=" + animData.targetValue, "progress=" + animData.progress, "animStats=" + animStats, "ease=" + animData.ease, "velocity=" + animData.velocity, "delay=" + animData.delay, "op=" + ((int) animData.op), "target=" + iAnimTarget);
    }

    private static void printSetupInUpdateLog(AnimData animData, IAnimTarget iAnimTarget, Object infoKeyForLog) {
        LogUtils.logThread("miuix_anim", "++++++ data.setup when op is update and no delay: " + String.format("p='%s'", animData.property.getName()), "tag=" + infoKeyForLog + "@" + infoKeyForLog.hashCode(), "value=" + animData.value, "start-v=" + animData.startValue, "target-v=" + animData.targetValue, "target=" + iAnimTarget, "ease=" + animData.ease, "progress=" + animData.progress, "velocity=" + animData.velocity, "delay=" + animData.delay, "op=" + ((int) animData.op));
    }

    private static void printUpdateAnimLog(AnimData animData, IAnimTarget iAnimTarget, TransitionInfo transitionInfo, double delta) {
        LogUtils.logThread("miuix_anim", "------ data.update: info.id=" + transitionInfo.id, String.format("p='%s'", animData.property.getName()), "tag=" + transitionInfo.key + "@" + transitionInfo.key.hashCode(), "op=" + ((int) animData.op), "frame=" + animData.frameCount, "value=" + animData.value, "start-v=" + animData.startValue, "target-v=" + animData.targetValue, "value_hex=" + Integer.toHexString((int) animData.value), "delta_s=" + delta, "interval=" + animData.frameInterval, "progress=" + animData.progress, "target=" + iAnimTarget, "justEnd=" + animData.justEnd, "init-t=" + animData.initTime, "start-t=" + animData.startTime, "velocity=" + animData.velocity);
    }
}

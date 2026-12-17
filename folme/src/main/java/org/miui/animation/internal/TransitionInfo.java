package org.miui.animation.internal;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.miui.animation.IAnimTarget;
import org.miui.animation.ValueTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.ColorProperty;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LinkNode;
import org.miui.animation.utils.LogUtils;

class TransitionInfo extends LinkNode<TransitionInfo> implements DesignReview{

    public static final byte INVALID = -2;
    public static final byte INIT = -1;
    public static final byte PREPARE = 0;
    public static final byte SETUP = 1;
    public static final byte START = 2;
    public static final byte CANCEL = 3;
    public static final byte END = 4;

    private static final AtomicInteger sIdGenerator = new AtomicInteger();

    public interface IUpdateInfoCreator {
        @NonNull UpdateInfo getUpdateInfo(FloatProperty property);
    }

    public final int id = sIdGenerator.incrementAndGet();

    public final IAnimTarget target;
    public final Object tag;

    public volatile Object key;

    public volatile AnimConfig config = new AnimConfig();
    @Nullable
    public volatile AnimState from;
    @NonNull
    public volatile AnimState to;

    public byte state = INIT;
    public long startTime;
    public long currentTime;
    public int frameCount;
    public boolean hasSendNotifyStart;
    public boolean hasOnStart;

    public List<UpdateInfo> updateList;
    public List<UpdateInfo> updateListForNotify = new ArrayList<>();

    public List<AnimTask> animTasks = new ArrayList<>();

    private final AnimStats mInfoAnimStats = new AnimStats();

    static void decreasePrepareCountForDelayAnim(AnimStats animStatsFromTask, AnimStats statsFromInfo,
                                                 UpdateInfo updateInfo, byte op) {
        if (op == AnimTask.OP_START
                && updateInfo.animInfo.delay > 0
                && animStatsFromTask.prepareCount > 0) {
            animStatsFromTask.prepareCount--;
            statsFromInfo.prepareCount--;
        }
    }

    // trace 1: Scheduler.to -> Scheduler.setup()
    // trace 2: Scheduler.update -> Scheduler.setup()
    static void setupAllInfoToTarget(TransitionInfo head) {
        IAnimTarget target = head.target;
        do {
            // 遍历TransitionInfo链表
            // 对animManager安装TransitionInfo
            target.animManager.setupTransition(head);
            head = head.remove();
        } while (head != null);
    }

    static void tickOnFrame(TransitionInfo info, long deltaNanos) {
        if (info.frameCount != 0 || info.config.startImmediately) {
            info.currentTime += deltaNanos;
        }
        info.frameCount++;
    }

    public TransitionInfo(IAnimTarget target, @Nullable AnimState f, @NonNull AnimState t, AnimConfigLink cLink) {
        this.target = target;
        // 因为 f 和 t 可能为临时的state，所以必须通过getState后赋值给from和to，
        // 临时state需要复制一个新对象用于动画
        from = getState(f);
        to = getState(t);
        tag = to.getTag();
        if (t.needDuplicate) {
            key = tag + String.valueOf(id);
        } else {
            key = tag;
        }
        updateList = null;
        initValueForColorProperty();
        config.copy(t.getConfig());
        if (cLink != null) {
            cLink.addTo(config);
        }
        target.getNotifier().addListeners(id, config);
    }

    private AnimState getState(AnimState state) {
        if (state != null && state.needDuplicate) {
            AnimState s = new AnimState();
            s.set(state);
            return s;
        } else {
            return state;
        }
    }

    public int getAnimCount() {
        return to.keySet().size();
    }

    public boolean containsProperty(FloatProperty property) {
        return to.contains(property);
    }

    public boolean hasUpdateInfo() {
        return updateList != null && !updateList.isEmpty();
    }

    private void initValueForColorProperty() {
        if (from == null) {
            return;
        }
        for (Object key : to.keySet()) {
            FloatProperty property = to.getTempProperty(key);
            if (!(property instanceof ColorProperty)) {
                continue;
            }
            double curValue = AnimValueUtils.getValueOfTarget(target, property, Double.MAX_VALUE);
            if (AnimValueUtils.isValid(curValue)) {
                continue;
            }
            double fv = from.get(target, property);
            if (AnimValueUtils.isValid(fv)) {
                target.setIntValue((ColorProperty) property, (int) fv);
            }
        }
    }

    // work in Scheduler thread or PredictTask
    // trace 1: Scheduler.setup -> TransitionInfo.setupAllInfoToTarget -> AnimManager.setupTransition
    // trace 2: PredictTask.predictDuration
    public void initUpdateList(IUpdateInfoCreator creator) {
        startTime = System.nanoTime();
        currentTime = startTime;
        frameCount = 0;
        AnimState f = from;
        AnimState t = to;
        boolean logEnabled = LogUtils.isLogMainEnabled();
        if (logEnabled) {
            LogUtils.debug("----- initUpdateList, id=" + id
                    + ", key=" + key + " " + key.hashCode()
                    + ", start-t=" + startTime
                    + ", f = " + f + ", t = " + t
                    + ", target=" + target
                    + ", config=" + config
            );
        }
        List<UpdateInfo> list = new ArrayList<>();
        for (Object key: t.keySet()) {
            FloatProperty property = t.getProperty(key);
            UpdateInfo update = creator.getUpdateInfo(property);
            boolean hasSetTo = AnimValueUtils.handleSetToValue(update);
            if (logEnabled) {
                LogUtils.debug(" |----- start get",
                        "update name=" + update.property.getName(),
                        "id=" + update.hashCode(),
                        "hasSetTo=" + hasSetTo,
                        " " + update
                );
            }
            list.add(update);
            if (update.animInfo.op == AnimTask.OP_FAILED) {
                update.animInfo.reuse();
                if (logEnabled) {
                    LogUtils.debug(" |----- reset",
                            "update name=" + update.property.getName(),
                            "id=" + update.hashCode(),
                            "hasSetTo=" + hasSetTo,
                            " " + update);
                }
            }
            update.animInfo.targetValue = t.get(target, property);
            if (f != null) {
                if (!hasSetTo) {
                    update.animInfo.startValue = f.get(target, property);
                }
            } else {
                double startValue = update.animInfo.startValue;
                double curValue = AnimValueUtils.getValueOfTarget(
                        target, property, startValue);
                boolean isCurValueValid = AnimValueUtils.isValid(curValue);
                if (isCurValueValid) {
                    update.animInfo.startValue = curValue;
                }
                if (CommonUtils.hasFlags(t.getConfigFlags(property), AnimConfig.FLAG_AUTO_INIT)) {
                    // 如果使用toWithInit接口，会进入以下逻辑
                    double initValue = t.getInit(target, property);
                    if (AnimValueUtils.isValid(initValue)) {
                        if (isCurValueValid) {
                            if (update.animInfo.op != AnimTask.OP_START && update.animInfo.op != AnimTask.OP_UPDATE) {
                                // toWithInit-功能1：如果 curValue已经初始化且没有正在进行的动画，则将init值赋值给startValue和value，相当于自动setTo
                                update.animInfo.value = update.animInfo.startValue = initValue;
                                if (logEnabled) {
                                    LogUtils.debug(" |----- force set startValue / value with init when this property is not running, op=" + update.animInfo.op
                                            + " start-v=init-v=" + initValue + " value=" + curValue);
                                }
                            }
                        } else {
                            // toWithInit-功能2：如果 curValue没有初始化过，则将init值赋值给startValue
                            update.animInfo.startValue = initValue;
                            if (logEnabled) {
                                LogUtils.debug(" |----- set startValue with init op=" + update.animInfo.op
                                        + " start-v=init-v=" + initValue + " value=" + curValue);
                            }
                        }
                    }
                }
                if (logEnabled) {
                    LogUtils.debug(" |----- f is null op=" + update.animInfo.op
                            + " start-v=" + startValue + " value=" + curValue);
                }
            }
            if (update.animInfo.op == AnimTask.OP_FAILED) {
                update.animInfo.value = update.animInfo.startValue;
                if (logEnabled) {
                    LogUtils.debug(" |----- after reset value <= start-v="
                            + update.animInfo.startValue + " " + update);
                }
            }
            if (logEnabled) {
                LogUtils.debug(" |----- finish get " + hasSetTo
                        + ", op=" + update.animInfo.op
                );
            }
        }
        refreshTasks(list, true);
    }

    // trace: AnimManager.removeSameAnim
    public void refreshTasks(List<UpdateInfo> newUpdateList, boolean isInit) {
        updateList = newUpdateList;
        int animCount = updateList.size();
        int startPos = 0;
        int taskCount = animCount / AnimTask.MAX_SINGLE_TASK_SIZE;
        taskCount = Math.max(1, taskCount);
        int animCountInTask = (int) Math.ceil((float) animCount / taskCount);
        // 如果1个 TransitionInfo 中要执行的动画数量超过 AnimTask.MAX_SINGLE_TASK_SIZE
        // 则平均分配所有动画任务到多个task中
        // 例：如果info里有6000条updateList，则需要拆分为 30 个AnimTask,每个Task 200个属性动画
        if (animTasks.size() < taskCount) {
            // 如果这次需要的taskCount比上次多，则添加task
            for (int i = animTasks.size(); i < taskCount; i++) {
                animTasks.add(new AnimTask());
            }
        } else {
            // 如果这次需要的taskCount比上次少，则移除多余的task
            animTasks.subList(taskCount, animTasks.size()).clear();
        }
        for (AnimTask task : animTasks) {
            task.info = this;
            int amount = startPos + animCountInTask > animCount ? animCount - startPos : animCountInTask;
            task.setup(startPos, amount);
            if (isInit) {
                task.animStats.prepareCount = amount;
            } else {
                task.updateAnimStats();
            }
            startPos += amount;
        }
    }

    public AnimStats getInfoAnimStats() {
        mInfoAnimStats.clear();
        for (AnimTask task : animTasks) {
            AnimStats.add(mInfoAnimStats, task.animStats);
        }
        return mInfoAnimStats;
    }

    @Override
    public String toString() {
        return "TransInfo{" +
                "id=" + id +
                ", key=" + key + "@" + key.hashCode() +
                ", state=" + state +
                ", propSize=" + to.keySet().size() +
                ", delay=" + config.delay +
                ", start-t=" + startTime +
                ", target=" + (target instanceof ValueTarget ? target.getTargetObject() : target) +
                ", next=" + next +
                '}';
    }

    @Override
    public String getDesignInfo() {
        StringBuilder b = new StringBuilder();
        // info start
        b.append('{');
        if (from != null) {
            b.append("\"").append("fromState").append("\": ");
            b.append(from.getDesignInfo());
            b.append(", ");
        }
        b.append("\"").append("toState").append("\": ");
        b.append(to.getDesignInfo());
        b.append(", ");
        b.append("\"").append("config").append("\": ");
        b.append(config.getDesignInfo());
        // info end
        b.append('}');
        return b.toString();
    }
}

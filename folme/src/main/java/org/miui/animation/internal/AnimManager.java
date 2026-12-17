package org.miui.animation.internal;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;

/**
 * AnimManager 的大部分方法均运行在Scheduler所在线程，
 * 只有回调部分会调度到Target的线程执行
 * @hide
 */
public class AnimManager implements TransitionInfo.IUpdateInfoCreator {

    IAnimTarget mTarget;

    /**
     * TransitionInfo的执行阶段分为
     * 1. init
     * 2. prepare
     * 3. start
     * 4. end/cancel
     */
    final ConcurrentHashMap<Integer, Object> mPrepareInfo = new ConcurrentHashMap<>();
    final ConcurrentHashMap<Object, TransitionInfo> mRunningInfo = new ConcurrentHashMap<>();
    final ConcurrentHashMap<FloatProperty, UpdateInfo> mUpdateMap = new ConcurrentHashMap<>();
    final ConcurrentHashMap<Object, TransitionInfo> mPendingRemovedInfo = new ConcurrentHashMap<>();

    final ConcurrentLinkedQueue<TransitionInfo> mWaitState = new ConcurrentLinkedQueue<>();

    final Map<Integer, TransitionInfo> mTempTransMap = new ConcurrentHashMap<>();
    final Map<Integer, TransitionInfo> mTempTransForUpdateMap = new ConcurrentHashMap<>();

    public ConcurrentHashMap<Long, TargetHandler> mObserverHandlerMap = new ConcurrentHashMap<>();

    private List<UpdateInfo> mUpdateInfoDiff;

    public void setTarget(IAnimTarget target) {
        mTarget = target;
    }

    // TODO WARNING:work in the thread which use Folme.clean
    public void clear() {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("- AnimManager.clear() " + mTarget + " trace:" + LogUtils.getStackTrace(5));
        }
        mUpdateMap.clear();
        clearRunningInfo();
        mPendingRemovedInfo.clear();
        mWaitState.clear();
        mPrepareInfo.clear();
        mTempTransMap.clear();
        mTempTransForUpdateMap.clear();
        mObserverHandlerMap.clear();
    }

    // TODO WARNING:work in the thread which use Folme.clean
    private void clearRunningInfo() {
        for (TransitionInfo info : mRunningInfo.values()) {
            mTempTransMap.remove(info.id);
            mTempTransForUpdateMap.remove(info.id);
        }
        mRunningInfo.clear();
    }

    // TODO WARNING:work in the thread where directly use IAnimTarget
    public boolean hasAnimSetup(){
        return !mPrepareInfo.isEmpty();
    }

    // TODO WARNING:work in the thread where directly use IAnimTarget or Folme
    public boolean isAnimRunning(FloatProperty... properties) {
        if (CommonUtils.isArrayEmpty(properties)
                && (!mRunningInfo.isEmpty() || !mWaitState.isEmpty())) {
            return true;
        }
        for (TransitionInfo info : mRunningInfo.values()) {
            if (containProperties(info, properties)) {
                return true;
            }
        }
        return false;
    }

    // TODO WARNING:work in the thread where directly use IAnimTarget or Folme
    private boolean containProperties(TransitionInfo info, FloatProperty... properties) {
        for (FloatProperty property : properties) {
            if (info.containsProperty(property)) {
                return true;
            }
        }
        return false;
    }

    // TODO WARNING:work in the thread where directly use IAnimTarget or Folme
    public double getVelocity(FloatProperty property) {
        return getUpdateInfo(property).velocity;
    }

    // TODO WARNING:work in the thread where directly use IAnimTarget or Folme
    public synchronized void setVelocity(FloatProperty property, float velocity) {
        getUpdateInfo(property).velocity = velocity;
    }

    // TODO WARNING:work in the thread where directly use IAnimTarget or Folme
    @NonNull
    @Override
    public synchronized UpdateInfo getUpdateInfo(FloatProperty property) {
        UpdateInfo update = mUpdateMap.get(property);
        if (update == null) {
            update = new UpdateInfo(property);
            UpdateInfo prev = mUpdateMap.putIfAbsent(property, update);
            if (prev != null) {
                update = prev;
            }
        }
        return update;
    }

    // work in target thread
    public boolean prepareAnim(TransitionInfo info) {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("-- AnimManager.prepareAnim of " + mTarget);
        }
        if (pendState(info)) {
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-- AnimManager.startAnim, pendState info.id=" + info.id);
            }
            return false;
        }
        mPrepareInfo.put(info.id, info);
        info.state = TransitionInfo.PREPARE;
        return true;
    }

    // work in target thread
    private boolean pendState(TransitionInfo info) {
        if (CommonUtils.hasFlags(info.to.flags, AnimState.FLAG_QUEUE)) {
            mWaitState.add(info);
            return true;
        }
        return false;
    }

    /**
     * work in target thread
     * trace: FolmeState.setTo
     * @param toState the target animState
     * @param oneTimeConfig the combined animConfig
     */
    public boolean setTo(AnimState toState, @Nullable AnimConfigLink oneTimeConfig) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug( "setTo start target=" + mTarget, "to=" + toState
                    + " config=" + oneTimeConfig);
        }
        for (Object key : toState.keySet()) {
            FloatProperty property = toState.getTempProperty(key);
            double value = toState.get(mTarget, property);
            UpdateInfo update = getUpdateInfo(property);
            if (enableLogMain) {
                LogUtils.debug("setTo setToValue=" + value + " " + property);
            }
            update.animInfo.startValue = value;
            update.animInfo.setToValue = value;
            // set value without thread check
            if (property instanceof IIntValueProperty) {
                mTarget.doSetIntValue((IIntValueProperty) property, (int) value);
            } else {
                if (update.useInt) {
                    LogUtils.debug("setTo Warning!! the property is not intValueProperty but useInt is true:" + property);
                }
                mTarget.doSetValue(property, (float) value);
            }
            mTarget.trackVelocity(property, value);
        }
        mTarget.setToNotify(toState, oneTimeConfig);
        if (enableLogMain) {
            LogUtils.debug("setTo done");
        }
        return true;
    }

    /**
     * 获取需要更新的TransitionInfo
     * work in Scheduler thread or PredictTask
     * @param list
     */
    void addToTransitionInfoList(List<TransitionInfo> list) {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug( "++++ addToTransitionInfoList before add",
                    "list.size=" + list.size(),
                    "target=" + mTarget);
        }
        for (TransitionInfo info : mRunningInfo.values()) {
            if (info.hasUpdateInfo()) {
                list.add(info);
            }
        }
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug( "++++ addToTransitionInfoList after add",
                    "list.size=" + list.size(),
                    "target=" + mTarget);
        }
    }

    // work in Scheduler thread
    public int getRunningTransitionCount() {
        return mRunningInfo.size();
    }

    // work in Scheduler thread
    public int getTotalAnimCount() {
        int count = 0;
        for (TransitionInfo info : mRunningInfo.values()) {
            count += info.getAnimCount();
        }
        return count;
    }

    // work in Scheduler thread
    // trace: from Scheduler.setup -> TransitionInfo.setupAllInfoToTarget
    void setupTransition(TransitionInfo info) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            StringBuilder builder = new StringBuilder();
            builder.append("----- setupTransition ").append(info);
            if (LogUtils.isLogDetailEnable()) {
                builder.append(" trace:").append(LogUtils.getStackTrace(7));
            }
            LogUtils.debug(builder.toString());
        }
        boolean hasStart = info.state == TransitionInfo.START;
        mRunningInfo.put(info.id, info);
        if (info.state < TransitionInfo.SETUP) {
            info.state = TransitionInfo.SETUP;
            mPrepareInfo.remove(info.id);
            if (info.config.getObserverLooper() != null
                    && !mObserverHandlerMap.containsKey(info.config.getObserverLooper().getThread().getId())) {
                mObserverHandlerMap.put(info.config.getObserverLooper().getThread().getId(),
                        new TargetHandler(info.config.getObserverLooper(), mTarget));
                if (enableLogMain) {
                    StringBuilder builder = new StringBuilder();
                    builder.append("----- setupTransition create TargetHandler for Looper ")
                            .append(info.config.getObserverLooper());
                    LogUtils.debug(builder.toString());
                }
            }
        }
        info.initUpdateList(this);
        removeSameAnim(info);
        if(!info.config.listeners.isEmpty() && hasStart){
            notifyReplaceTargetListeners(info);
        }
    }

    // work in Scheduler thread
    private void removeSameAnim(TransitionInfo newInfo) {
        // 因为这个逻辑在 AnimManager 中，意味着 newInfo 和 mRunningInfo 同属一个target
        for (TransitionInfo runInfo : mRunningInfo.values()) {
            if (runInfo == newInfo) {
                continue;
            }
            List<UpdateInfo> runInfoUpdateList = new ArrayList<>(runInfo.updateList);
            if (mUpdateInfoDiff == null) {
                mUpdateInfoDiff = new ArrayList<>();
            }
            for (UpdateInfo update : runInfoUpdateList) {
                if (!newInfo.to.contains(update.property)) {
                    mUpdateInfoDiff.add(update);
                }
            }
            if (mUpdateInfoDiff.isEmpty()) {
                // 同对象属性全量打断时（例：有4个属性做动画，4个都被新动画替换）
                // mUpdateList为空说明新添加的动画info和当前运行的动画info的每个动画属性完全一致，
                // 这时需要终止旧的动画info，启动新的动画info
                if (runInfo.id != newInfo.id) {
                    if (LogUtils.isLogMainEnabled()) {
                        LogUtils.debug("----- notifyEndOrCancel-REPLACE in removeSameAnim, " + runInfo);
                    }
                    notifyTransitionEndOrCancel(runInfo, TargetHandler.ANIM_MSG_REPLACED, AnimTask.OP_CANCEL);
                }
            } else if (mUpdateInfoDiff.size() != runInfoUpdateList.size()) {
                // 同对象属性差量打断时（例：有4个属性做动画，其中2个被新动画替换）
                // 新的动画info的部分属性在当前运行info中不存在，需要使用mUpdateInfoDiff刷新当前info中的AnimTask
                runInfo.refreshTasks(mUpdateInfoDiff, false);
                mUpdateInfoDiff = null;
            } else {
                mUpdateInfoDiff.clear();
            }
        }
    }

    void notifyReplaceTargetListeners(TransitionInfo info) {
        TargetHandler handler = mTarget.handler;
        if (handler.isInTargetThread()) {
            handler.onReplaceListeners(info);
        } else {
            mTempTransMap.put(info.id, info);
            handler
                    .obtainMessage(TargetHandler.ANIM_MSG_REPLACE_LISTENER, info.id, 0)
                    .sendToTarget();
        }
    }

    // work in Scheduler thread and switch to target thread
    void notifyTransitionBegin(TransitionInfo info, @Nullable List<UpdateInfo> updateList, boolean notifyUpdate) {
        TargetHandler handler = mTarget.handler;
        info.hasSendNotifyStart = true;
        info.state = TransitionInfo.START;
        if (info.config.getObserverLooper() != null) {
            List<UpdateInfo> mirrorUpdateList = updateList == null ? null : new ArrayList<>(updateList);
            TargetHandler obHandler =
                    mObserverHandlerMap.get(info.config.getObserverLooper().getThread().getId());
            if (obHandler != null) {
                mTempTransMap.put(info.id, info);
                obHandler
                        .obtainMessage(TargetHandler.ANIM_MSG_START, info.id, notifyUpdate ? 1:0, mirrorUpdateList)
                        .sendToTarget();
                return;
            }
        }
        if (handler.isInTargetThread()) {
            handler.onStart(info, updateList, notifyUpdate);
        } else {
            List<UpdateInfo> mirrorUpdateList = updateList == null ? null : new ArrayList<>(updateList);
            mTempTransMap.put(info.id, info);
            handler
                    .obtainMessage(TargetHandler.ANIM_MSG_START, info.id, notifyUpdate ? 1:0, mirrorUpdateList)
                    .sendToTarget();
        }
    }

    // work in Scheduler thread and switch to target thread
    void notifyTransitionUpdate(TransitionInfo info, @Nullable List<UpdateInfo> updateList) {
        TargetHandler handler = mTarget.handler;
        if (info.config.getObserverLooper() != null) {
            List<UpdateInfo> mirrorUpdateList = updateList == null ? null : new ArrayList<>(updateList);
            TargetHandler obHandler =
                    mObserverHandlerMap.get(info.config.getObserverLooper().getThread().getId());
            if (obHandler != null) {
                mTempTransForUpdateMap.put(info.id, info);
                obHandler
                        .obtainMessage(TargetHandler.ANIM_MSG_UPDATE, info.id, 0, mirrorUpdateList)
                        .sendToTarget();
                return;
            }
        }
        if (handler.isInTargetThread()) {
            handler.onUpdate(info, updateList);
        } else {
            List<UpdateInfo> mirrorUpdateList = updateList == null ? null : new ArrayList<>(updateList);
            mTempTransForUpdateMap.put(info.id, info);
            handler
                    .obtainMessage(TargetHandler.ANIM_MSG_UPDATE, info.id, 0, mirrorUpdateList)
                    .sendToTarget();
        }
    }

    // work in Scheduler thread and switch to target thread
    void notifyTransitionEndOrCancel(TransitionInfo info, int msg, int reason) {
        TargetHandler handler = mTarget.handler;
        if (info.state >= TransitionInfo.START) {
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug(String.format("------ do notifyTransEndOrCancel after start, msg=%d, op=%d, info=%s", msg, reason, info));
            }
            removeRunningInfo(info);
            if (info.config.getObserverLooper() != null) {
                TargetHandler obHandler =
                        mObserverHandlerMap.get(info.config.getObserverLooper().getThread().getId());
                if (obHandler != null) {
                    mTempTransMap.put(info.id, info);
                    obHandler.obtainMessage(msg, info.id, reason, info)
                            .sendToTarget();
                    return;
                }
            }
            if (handler.isInTargetThread()) {
                if (msg == TargetHandler.ANIM_MSG_REPLACED) {
                    handler.onReplaced(info);
                } else {
                    handler.onEnd(info, reason);
                }
            } else {
                mTempTransMap.put(info.id, info);
                handler.obtainMessage(msg, info.id, reason, info)
                        .sendToTarget();
            }
        } else {
            // 连续使用 Folme.to 时，会出现未 setup 的动画被覆盖移除的情况
            // 比如在按压动画还没开始时进行抬手动画，则最后抬手动画因为所有属性都是fail，没有实际执行动画
            // 会在 updateTarget 流程中进入这个逻辑
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug(String.format("------ do notifyTransEndOrCancel before start, msg=%d, op=%d, info=%s", msg, reason, info));
            }
            removeRunningInfo(info);
            mTarget.post(new Runnable() {
                @Override
                public void run() {
                    if (LogUtils.isLogMoreEnable()) {
                        LogUtils.debug("------ do notifyTransEndOrCancel before start -> removeListeners info=" + info);
                    }
                    mTarget.getNotifier().removeListeners(info.id);
                }
            });
        }
    }

    // TODO 需要研究下用法是否合理
    public void notifyRemoveWait() {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("- notifyRemoveWait target:" + mTarget + " trace:" + LogUtils.getStackTrace(5));
        }
        TargetHandler handler = mTarget.handler;
        if (handler.isInTargetThread()) {
            handler.onRemoveWait();
        } else {
            handler.sendEmptyMessage(TargetHandler.ANIM_MSG_REMOVE_WAIT);
        }
    }

    // work in Scheduler thread
    void removeRunningInfo(TransitionInfo info) {
        mRunningInfo.remove(info.id);
        boolean isAnimRunning = isAnimRunning();
        if (!isAnimRunning) {
            mUpdateMap.clear();
        }
        if (LogUtils.isLogMoreEnable()) {
            StringBuilder builder = new StringBuilder();
            builder.append("----- removeRunningInfo")
                    .append(" ,id=").append(info.id)
                    .append(" ,key=").append(info.key).append(" ").append(info.key.hashCode())
                    .append(" ,runningInfo.size=").append(mRunningInfo.size())
                    .append(" ,isAnimRunning=").append(isAnimRunning)
                    .append(" ,target=").append(mTarget);
            if (LogUtils.isLogDetailEnable()) {
                builder.append('\n');
                if (mRunningInfo.size() > 0) {
                    for (TransitionInfo restInfo : mRunningInfo.values()) {
                        builder.append(" |-- after remove resetRunInfo = ").append(restInfo).append('\n');
                    }
                }
            }
            LogUtils.debug(builder.toString());
        }
    }

    @Nullable
    TransitionInfo getRunningTransInfoByToState(AnimState toState) {
        boolean enableMoreLog = LogUtils.isLogMoreEnable();
        for (TransitionInfo info : mRunningInfo.values()) {
            if (info.to == toState) {
                if (enableMoreLog) {
                    LogUtils.debug("getRunningTransInfoByToState info.to == toState: " + toState);
                }
                return info;
            } else if (toState.needDuplicate && info.to.getTag().equals(toState.getTag())) {
                // for state such as defaultTo
                if (enableMoreLog) {
                    LogUtils.debug("getRunningTransInfoByToState info.to != toState: " + info.to);
                }
                return info;
            }
        }
        return null;
    }

    // work in target thread
    public void cancel() {
        mWaitState.clear();
        for (TransitionInfo info : mRunningInfo.values()) {
            notifyTransitionEndOrCancel(info, TargetHandler.ANIM_MSG_END, AnimTask.OP_CANCEL);
        }
    }
}

package org.miui.animation.internal;

import android.os.Handler;
import android.util.Log;
import android.util.Pair;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.miui.animation.Folme;
import org.miui.animation.IAnimTarget;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.utils.BoostHelper;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LinkNode;
import org.miui.animation.utils.LogUtils;

/**
 * @hide
 */
class AnimScheduler {

    @Deprecated
    static final int MSG_TO = 1;
    @Deprecated
    static final int MSG_UPDATE = 2;
    @Deprecated
    static final int MSG_RUN = 3;
    @Deprecated
    static final int MSG_SET_TO = 4;
    @Deprecated
    static final int MSG_CLEAN = 5;
    protected HashMap<Integer, Boolean> mAnimTaskSchedMap = null;
    private final Set<IAnimTarget> mOneShotTargets = new HashSet<>();
    protected final Set<IAnimTarget> mRunningTarget = new HashSet<>();
    protected final Map<IAnimTarget, AnimOperationInfo> mOpMap = new ConcurrentHashMap<>();

    protected final Map<IAnimTarget, TransitionInfo> mPrepareTransMap = new HashMap<>();
    private final List<AnimTask> mTaskStackList = new ArrayList<>();
    private final List<IAnimTarget> mPreDelTargetList = new ArrayList<>();

    private final List<TransitionInfo> mTransListForRun = new ArrayList<>();
    private final List<AnimTask> mAnimTaskForRun = new ArrayList<>();
    private final List<TransitionInfo> mTempTargetRunningInfo = new ArrayList<>();

    public Handler handler = null;
    public final long runnerThreadId;
    public final AtomicInteger runningStackCount = new AtomicInteger();

    protected FolmeEngine mEngine;
    protected boolean mHasTaskStackRunning;

    //private volatile int mRunningTransitionCount = 0;
    private int mRunningAnimCount = 0;
    private long mTotalTNanos = 0;
    private int mFrameCount = 0;

    private volatile boolean mStart;
    private volatile boolean mRunnerStart;

    private final int[] mTaskStackSplitInfo = new int[2];

    AnimScheduler(FolmeEngine engine) {
        this.mEngine = engine;
        this.runnerThreadId = Thread.currentThread().getId();
    }

    public void destroy() {

    }

    public Set<IAnimTarget> getOneShotTargets() {
        return mOneShotTargets;
    }

    public void addToOneShot(IAnimTarget animTarget) {
        mOneShotTargets.add(animTarget);
    }

    public void removeFromOneShot(IAnimTarget animTarget) {
        mOneShotTargets.remove(animTarget);
    }

    public void setOperation(AnimOperationInfo opInfo) {
        if (opInfo.target.isAnimRunning()) {
            opInfo.sendTime = System.nanoTime();
            if (!mHasTaskStackRunning) {
                // 如果update执行结束，但还没有开始下一次的doAnimationFrame，则立即执行operation操作（cancel、end）
                if (LogUtils.isLogMainEnabled()) {
                    Log.i(CommonUtils.TAG,
                            "++ setOperation: mHasTaskStackRunning is false, execute setOperation immediately");
                }
                doOperationForTarget(opInfo);
            } else {
                mOpMap.put(opInfo.target, opInfo);
                if (LogUtils.isLogMainEnabled()) {
                    Log.i(CommonUtils.TAG,
                            "++ setOperation: mHasTaskStackRunning is true, pending setOperation");
                }
            }
        }
    }

    private void doOperationForTarget(AnimOperationInfo opInfo) {
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        List<TransitionInfo> transList = new ArrayList<>();
        IAnimTarget target = opInfo.target;
        target.animManager.addToTransitionInfoList(transList);
        for (TransitionInfo info : transList) {
            if (enableLogMore) {
                LogUtils.debug("-- doOperationForTarget -> update transInfo " + info);
            }
            // FolmeState调用end或者cancel时会通过setOperation把target加入mOpMap，
            // 所以只要不是用户调用end或者cancel，targetOpInfo 通常为空
            if (opInfo != null && info.startTime > opInfo.sendTime) {
                opInfo = null;
            }
            AnimStats infoAnimStats = info.getInfoAnimStats();
            if (infoAnimStats.isStarted()) {
                doOperationForUpdateInfoList(info, opInfo, infoAnimStats, info.updateList);
            }
            if (!infoAnimStats.isRunning()) {
                int actionMsg = (opInfo != null && opInfo.op == AnimTask.OP_CANCEL) ? AnimTask.OP_CANCEL : AnimTask.OP_END;
                if (enableLogMore) {
                    LogUtils.debug("--- notifyTransitionEndOrCancel from doOperationForTarget msg=" + actionMsg + ":" + info);
                }
                target.animManager.notifyTransitionUpdate(info, info.updateListForNotify);
                // 经过handleUpdate后，如果发现该transitionInfo的动画结束，则会进行通知
                target.animManager.notifyTransitionEndOrCancel(info, TargetHandler.ANIM_MSG_END, actionMsg);
            }
            if (enableLogMore) {
                LogUtils.debug("-- doOperationForTarget , id=" + info.id
                        , "key=" + info.key
                        , "targetOpInfo=" + opInfo
                        , "info.startTime=" + info.startTime
                        , "targetOpInfo.time=" + (opInfo != null ? opInfo.sendTime : null)
                        , "statsFromInfo.isRunning=" + infoAnimStats.isRunning()
                        , "statsFromInfo=" + infoAnimStats
                        , "target=" + target
                );
            }
        }
    }

    private void doOperationForUpdateInfoList(TransitionInfo info, AnimOperationInfo opInfo,
                                              AnimStats infoAnimStats, List<UpdateInfo> updateInfoList) {
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        boolean isTransitionStart = info.state == TransitionInfo.START;
        for (AnimTask task : info.animTasks) {
            for (int i = task.startPos, n = i + task.getAnimCount(); i < n; i++) {
                UpdateInfo updateInfo = updateInfoList.get(i);
                if (updateInfo != null) {
                    boolean handled = handleSetToPropertyOnUpdate(updateInfo, task.animStats, infoAnimStats);
                    if (enableLogMore) {
                        LogUtils.debug(" |---- step0",
                                "doSetTo " + handled,
                                updateInfo);
                    }
                    if (opInfo != null && isTransitionStart && !handled) {
                        changeRunningPropertyOp(updateInfo, opInfo, task.animStats, infoAnimStats, info.target);
                        if (enableLogMore) {
                            LogUtils.debug(" |---- step2 changeRunningPropertyOp finish taskInfo "+ task.info);
                        }
                    }
                }
            }
        }
    }

    protected final boolean isInMainThread(long currentTid) {
        return runnerThreadId == currentTid;
    }

    final void execute(Runnable action) {
        if (isInMainThread(Thread.currentThread().getId())) {
            action.run();
            return;
        }
        if (handler != null) {
            handler.post(action);
        } else {
            Log.w(CommonUtils.TAG,
                    "execute warning!! this scheduler has no handler, trace: "
                            + LogUtils.getStackTrace(8));
            action.run();
        }
    }

    @Deprecated
    void executePendingSetTo(IAnimTarget target, AnimState to) {
        SetToInfo info = new SetToInfo();
        info.target = target;
        if (to.needDuplicate) {
            info.state = new AnimState();
            info.state.set(to);
        } else {
            info.state = to;
        }
        Handler handler = this.handler;
        if (handler == null) {
            Log.w(CommonUtils.TAG,
                    "executeSetTo warning!! this scheduler has no handler, so direct run executePendingSetTo(info) trace: "
                    + LogUtils.getStackTrace(8));
        }
        if (isInMainThread(Thread.currentThread().getId()) || handler == null) {
            pendingSetTo(info);
        } else {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    pendingSetTo(info);
                }
            });
        }
    }

    void executeTo(TransitionInfo info) {
        if (LogUtils.isLogDetailEnable()) {
            LogUtils.debug("++ executeTo");
        }
        if (info.config.delay > 0) {
            if (handler != null) {
                boolean enableLogMain = LogUtils.isLogMainEnabled();
                if (enableLogMain) {
                    LogUtils.debug("-- to with delay " + "Scheduler@" + hashCode() + " " + info);
                }
                handler.postDelayed(
                        () -> to(info),
                        info.config.delay);
            }
            return;
        }
        if (isInMainThread(Thread.currentThread().getId())) {
            to(info);
            return;
        }
        if (handler != null) {
            handler.post(() -> to(info));
        } else {
            Log.w(CommonUtils.TAG,
                    "executeTo warning!! this scheduler has no handler, so direct run to(info) trace: "
                            + LogUtils.getStackTrace(8));
            to(info);
        }
    }

    void executeDoAnimOnFrame(long frameTimeNanos, long deltaTNanos) {
        if (isInMainThread(Thread.currentThread().getId())) {
            // 如果在一个线程，避免频繁创建 Runnable
            doAnimationFrame(frameTimeNanos, deltaTNanos);
            return;
        }
        if (this.handler != null) {
            handler.post(() -> doAnimationFrame(frameTimeNanos, deltaTNanos));
        } else {
            Log.w(CommonUtils.TAG,
                    "executeOnFrame warning!! this scheduler has no handler, trace: "
                            + LogUtils.getStackTrace(8));
            doAnimationFrame(frameTimeNanos, deltaTNanos);
        }
    }

    void executeNotifyTransitionBegin(@NonNull TransitionInfo info) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("----- TaskStackRunner before update : notifyTransitionBegin ");
        }
        if (isInMainThread(Thread.currentThread().getId())) {
            // 如果在一个线程，避免频繁创建 Runnable
            notifyTransitionBegin(info);
            return;
        }
        if (this.handler != null) {
            handler.post(() -> notifyTransitionBegin(info));
        } else {
            Log.w(CommonUtils.TAG,
                    "executeNotifyTransitionBegin warning!! this scheduler has no handler, trace: "
                            + LogUtils.getStackTrace(8));
            notifyTransitionBegin(info);
        }
    }

    void executeUpdate() {
        if (LogUtils.isLogDetailEnable()) {
            LogUtils.debug("-- executeUpdate");
        }
        if (isInMainThread(Thread.currentThread().getId())) {
            // 如果在一个线程，避免频繁创建 Runnable
            update();
            return;
        }
        if (this.handler != null) {
            handler.post(this::update);
        } else {
            Log.w(CommonUtils.TAG,
                    "executeUpdate warning!! this scheduler has no handler, trace: "
                            + LogUtils.getStackTrace(8));
            update();
        }
    }

    // work in target thread
    @Deprecated
    protected final void pendingSetTo(SetToInfo setToInfo) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        IAnimTarget target = setToInfo.target;
        if (enableLogMain) {
            LogUtils.debug("-- setTo " + "Scheduler@" + hashCode() + " " + setToInfo + " " + target);
        }
        AnimState toState = setToInfo.state;
        setToInfo.target.animManager.setTo(toState, null);
        for (Object propertyKey : toState.keySet()) {
            FloatProperty property = toState.getProperty(propertyKey);
            UpdateInfo update = target.animManager.mUpdateMap.get(property);
            if (update == null) {
                continue;
            }
            double setToValue = toState.get(target, property);
            if (enableLogMain) {
                LogUtils.debug("-- setTo setToValue=" + setToValue + " " + property + " toState " + toState);
            }
            update.animInfo.startValue = setToValue;
            update.animInfo.setToValue = setToValue;
            // set value without thread check
            if (update.useInt && property instanceof IIntValueProperty) {
                target.doSetIntValue((IIntValueProperty) property, update.getIntValue());
            } else {
                if (update.useInt) {
                    LogUtils.debug("-- setTo Warning!! the property is " + property);
                }
                target.doSetValue(property, update.getFloatValue());
            }
        }
        if (enableLogMain) {
            LogUtils.debug("-- setTo done " + target);
        }
    }

    // step 1
    // trace: FolmeState.to -> FolmeState.fromTo -> FolmeEngine.toAnim -> Scheduler.executeTo
    protected final void to(@Nullable TransitionInfo info) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("-- to " + "Scheduler@" + hashCode() + " " + info);
        }
        if (info != null) {
            // 将target和其对应的info放入mPrepareTransMap, 会在setup中安装后从map中移除
            addToMap(info.target, info, mPrepareTransMap);
            if (!mHasTaskStackRunning) {
                if (enableLogMain) {
                    LogUtils.debug("-- to->startEngine");
                }
                startEngine();
            }
        }
        mRunningAnimCount = getTotalAnimCount();
    }

    // step 2
    // trace 1: Scheduler.to
    // trace 2: Scheduler.update, check and setup the anim start during running
    private void setup() {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("--- setup" +
                    " prepareTrans.size=" + mPrepareTransMap.size() +
                    " runningTarget.size=" + mRunningTarget.size() + " Scheduler@" + hashCode());
        }
        if (mAnimTaskSchedMap == null) {
            mAnimTaskSchedMap = new HashMap<>();
        }
        // 遍历map中的所有TransitionInfo，将需要做的动画的target添加到runningTarget
        for (TransitionInfo info : mPrepareTransMap.values()) {
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("---- setupAllInfoToTarget-> " + info);
            }
            mRunningTarget.add(info.target);
            TransitionInfo.setupAllInfoToTarget(info);
        }
        mPrepareTransMap.clear();
    }

    // step 3
    // do after setup finished
    private void startEngine() {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("-- startEngine mRunnerStart=" + mRunnerStart + " Scheduler@" + hashCode());
        }
        if (!mRunnerStart) {
            mRunnerStart = true;
            mEngine.start();
        }
    }

    // step 4
    // trace: after FolmeEngine.start() then
    // VSYNC -> Choreographer.postFrameCallback
    //          -> AnimationHandler.mChoreographerCallback.doFrame
    //              -> AnimationFrameCallbackProvider.AnimationCallbackDispatcher.dispatchAnimationFrame
    //                  -> AnimationHandler.doAnimationFrame
    //                      -> (AnimationHandler.AnimationFrameCallback) FolmeEngine.doAnimationFrame
    //                          -> FolmeEngine.doAnimOnFrame
    //                              -> Scheduler.executeDoAnimOnFrame
    protected final void doAnimationFrame(long frameTimeNanos, long deltaTNanos) {
        //Trace.beginSection("Folme_Scheduler_do_frame");
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        if (enableLogMore) {
            LogUtils.debug(String.format("++ doAnimationFrame: deltaTNanos=%d Scheduler@%s", deltaTNanos, hashCode()));
        }
        if (mRunnerStart) {
            long averageDeltaNanos = AndroidEngine.getInst().getAverageDeltaNanos();
            boolean needRunAnim = false;
            setup();
            if (enableLogMore) {
                LogUtils.debug(String.format("++ doAnimationFrame: |-> mRunnerStart after setup: mRunningTarget.size=%s", mRunningTarget.size()));
            }
            if (!mRunningTarget.isEmpty()) {
                if (!mStart) {
                    mStart = true;
                    mTotalTNanos = 0;
                    mFrameCount = 0;
                    needRunAnim = true;
                } else if (!mHasTaskStackRunning) {
                    needRunAnim = true;
                }
                if (enableLogMore) {
                    LogUtils.debug(
                            String.format("++ doAnimationFrame: |--> hasRunningTarget mStart=%s mHasTaskStackRunning=%s needRunAnim=%s",
                                    mStart, mHasTaskStackRunning, needRunAnim));
                }
            }
            if (needRunAnim) {
                runAnimTaskOnFrame(frameTimeNanos, deltaTNanos, averageDeltaNanos);
            }
            releaseIdleOneShotTargetAfterRun();
        }
        //LogUtils.testDebug("Scheduler doAnimationFrame cost " + cost + " mRunningTarget.size() "
        // + mRunningTarget.size() + " animCount " + mRunningAnimCount);
        //Trace.endSection();
    }

    // step 4.1
    // do in doAnimationFrame
    protected void runAnimTaskOnFrame(long nowNanos, long deltaTNanos, long averageDeltaNanos) {
        Set<IAnimTarget> runningTarget = new HashSet<>(mRunningTarget);
        mTotalTNanos += deltaTNanos;
        if (deltaTNanos > 0) {
            mFrameCount++;
        }
        long effectiveDeltaNanos = averageDeltaNanos;
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        if (enableLogMore) {
            LogUtils.debug("+++ runAnimTaskOnFrame start frameCount=" + mFrameCount
                    + "nowNanos=" + nowNanos + " deltaTNanos=" + deltaTNanos
                    + " averageDelta=" + averageDeltaNanos + " Scheduler@" + hashCode());
        }
        ThreadPoolUtil.getSplitCount(Math.max(0, mRunningAnimCount - AnimTask.MAX_MAIN_THREAD_TASK_SIZE), mTaskStackSplitInfo);
        int maxStackCount = mTaskStackSplitInfo[0];
        int maxAnimCountInStack = mTaskStackSplitInfo[1];
        if (BoostHelper.enableBoostBigCpu.get()
                && !BoostHelper.hasBoostBigCpu.get()
                && Folme.appContext != null) {
            BoostHelper.hasBoostBigCpu.set(true);
            int schedulerTid = (int) handler.getLooper().getThread().getId();
            try {
                BoostHelper.getInstance().setTurboSchedActionWithBoostFrequency(
                        new int[]{schedulerTid}, 3000, Folme.appContext
                );
            } catch (Exception e) {
            }
        }
        // 将所有Target需要进行的TransitionInfo都加入到mTransListForRun中
        for (IAnimTarget target : runningTarget) {
            target.animManager.addToTransitionInfoList(mTransListForRun);
        }
        for (TransitionInfo info : mTransListForRun) {
            TransitionInfo.tickOnFrame(info, effectiveDeltaNanos);
            mAnimTaskForRun.addAll(info.animTasks);
        }
        assignAnimTaskToStack(mAnimTaskForRun, maxAnimCountInStack, maxStackCount);
        mHasTaskStackRunning = !mTaskStackList.isEmpty();
        runningStackCount.getAndAdd(mTaskStackList.size());
        if (enableLogMore) {
            LogUtils.debug("+++ runAnimTaskOnFrame mTaskStackList.size " + mTaskStackList.size());
        }
        int frameCount = 1;
        double delta = (double) effectiveDeltaNanos / CommonUtils.UNIT_MILLIS_SECOND;
        /*
        if (deltaTNanos > averageDeltaNanos) {
            frameCount = Math.round((float) deltaTNanos / averageDeltaNanos);
        }
         */
        if (mHasTaskStackRunning) {
            AnimTask mainThreadStack = mTaskStackList.get(0);
            if (mTaskStackList.size() > 1) {
                for (int i = 1; i < mTaskStackList.size(); i++) {
                    // 由于异步任务不会产生过多主循环耗时，让异步任务优先执行
                    AnimTask.asyncStart(mTaskStackList.get(i), this, mTotalTNanos, deltaTNanos, frameCount, delta);
                }
            }
            // 只有第一个任务栈在主线程运行
            AnimTask.start(mainThreadStack, this, mTotalTNanos, deltaTNanos, frameCount, delta);
        }
        boolean isAllTransFinish = mTransListForRun.isEmpty();
        mTransListForRun.clear();
        mAnimTaskForRun.clear();
        mTaskStackList.clear();
        if (enableLogMore) {
            LogUtils.debug(String.format("--- runAnimTaskOnFrame finish isAllTransFinish:%s mHasTaskStackRunning:%s",
                    isAllTransFinish, mHasTaskStackRunning));
        }
        if (isAllTransFinish && !mHasTaskStackRunning) {
            if (enableLogMore) {
                LogUtils.debug("--- runAnimTaskOnFrame->endRunner: no transList then endRunner");
            }
            endEngine();
        }
    }

    protected final void notifyTransitionBegin(TransitionInfo info) {
        info.target.animManager.notifyTransitionBegin(info, info.updateList, false);
    }

    // step 5
    // trace: AnimTask.run (if sTaskCount == 0) -> FolmeEngine.update -> Scheduler.executeUpdate
    protected final void update() {
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        if (enableLogMore) {
            LogUtils.debug("-- update from runningStackCount == 0 frameCount=" + mFrameCount + " Scheduler@" + hashCode());
        }
        boolean isRunning = false;
        mRunningAnimCount = 0;
        Set<IAnimTarget> runningTarget = new HashSet<>(mRunningTarget);
        for (IAnimTarget target : runningTarget) {
            if (updateTarget(target, mTempTargetRunningInfo)
                    || prepareWaitTransAfterUpdated(target)) {
                isRunning = true;
            } else {
                mPreDelTargetList.add(target);
            }
            mRunningAnimCount += target.animManager.getTotalAnimCount();
        }
        // updateTarget 中会发送回调，在回调中可能会发起新的动画
        // mHasTaskStackRunning 必须在回调后置为 false
        // 否则回调中发起的动画会直接setup，而不是等到update流程后再setup
        mHasTaskStackRunning = false;
        if (!mPreDelTargetList.isEmpty()) {
            mRunningTarget.removeAll(mPreDelTargetList);
            mPreDelTargetList.clear();
        }
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("-- update after traversal all target",
                    "mRunningAnimCount=" + mRunningAnimCount,
                    "mPrepareTransMap.size=" + mPrepareTransMap.size(),
                    "mRunningTarget.size=" + mRunningTarget.size()
                    );
        }
        if (mRunningAnimCount == 0) {
            if (mAnimTaskSchedMap != null) {
                mAnimTaskSchedMap.clear();
            }
            BoostHelper.hasBindBigCpu.set(false);
            BoostHelper.hasBoostBigCpu.set(false);
        }
        boolean hasPrepareTrans = !mPrepareTransMap.isEmpty();
        boolean hasRunningTarget = !mRunningTarget.isEmpty();
        if (hasPrepareTrans || hasRunningTarget) {
            if (enableLogMore) {
                LogUtils.debug("-- update finish->startRunner hasPrepareTrans:" + hasPrepareTrans + " hasRunningTarget:" + hasRunningTarget);
            }
            startEngine();
            isRunning = true;
        }
        if (!isRunning) {
            if (enableLogMore) {
                LogUtils.debug("-- update->endRunner when isRunning is false");
            }
            endEngine();
        }
    }

    // step 6
    // trace 1: FolmeEngine.update (when mPrepareTransMap.isEmpty())
    // trace 2: Scheduler.doAnimationFrame -> Scheduler.runAnimTaskOnFrame
    private void endEngine() {
        boolean enableMainLog = LogUtils.isLogMainEnabled();
        if (enableMainLog) {
            LogUtils.debug("-- endEngine Scheduler@" + hashCode());
        }
        mRunningTarget.clear();
        if (enableMainLog) {
            LogUtils.debug("-- endEngine after mRunningTarget.clear()");
        }
        if (mStart) {
            if (enableMainLog) {
                LogUtils.debug("-- endEngine",
                        "frames=" + mFrameCount,
                        "total_time_ms=" + mTotalTNanos / 1000000,
                        "Scheduler@" + hashCode()
                );
            }
            mStart = false;
            mRunnerStart = false;
            mTotalTNanos = 0;
            mFrameCount = 0;
            mEngine.end();
        }
    }

    private void releaseIdleOneShotTargetAfterRun() {
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        if (enableLogMore) {
            LogUtils.debug("--- releaseIdleOneShotTargetAfterRun");
        }
        List<IAnimTarget> delTargets = null;
        Collection<IAnimTarget> oneShotTargets = mEngine.getOneShotTargets();
        if (oneShotTargets.isEmpty()) {
            return;
        }
        for (IAnimTarget target:oneShotTargets) {
            if (target.isIdle()) {
                if (delTargets == null) {
                    delTargets = new ArrayList<>();
                }
                delTargets.add(target);
            }
        }
        if (delTargets != null) {
            for (IAnimTarget delTarget : delTargets) {
                if (enableLogMore) {
                    LogUtils.debug(" |--- clean idle oneshot target " + delTarget);
                }
                if (delTarget.hasFlags(IAnimTarget.FLAT_ONESHOT)) {
                    removeFromOneShot(delTarget);
                }
                Folme.clean(delTarget);
            }
        }
    }

    /**
     * step 5.1
     * trace: Scheduler.update
     * 遍历每个target的transList，检查每个TransitionInfo,并把动画生命周期的回调发送出去
     * @param target 需要更新的target
     * @param transList 动画信息集合，外部传入用于target从动画管理器获取所有动画信息装载进去
     *                  update结束后会清空给下一个target用
     * @return
     */
    private boolean updateTarget(IAnimTarget target, List<TransitionInfo> transList) {
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        target.animManager.addToTransitionInfoList(transList);
        if (enableLogMore) {
            LogUtils.debug("--- update->updateTarget start transList " + transList.size() + " " + target);
        }
        int runCount = 0;
        int animStartAfterCancel = 0;
        AnimOperationInfo targetOpInfo = mOpMap.get(target);
        for (TransitionInfo info : transList) {
            if (enableLogMore) {
                LogUtils.debug("--- update->updateTarget-> update transInfo " + info);
            }
            if (info.state == TransitionInfo.PREPARE) {
                runCount++;
                if (enableLogMore) {
                    LogUtils.debug("---- update->updateTarget-> this info isInfoOnPrepare runCount " + runCount);
                }
                continue;
            }
            // FolmeState调用end或者cancel时会通过setOperation把target加入mOpMap，
            // 所以只要不是用户调用end或者cancel，targetOpInfo 通常为空
            // todo 重写 end 和 cancel 时需要review这里的逻辑
            if (targetOpInfo != null && info.startTime > targetOpInfo.sendTime) {
                targetOpInfo = null;
                animStartAfterCancel++;
            }
            AnimStats infoAnimStats = info.getInfoAnimStats();
            if (infoAnimStats.isStarted()) {
                updateTransInfo(info, targetOpInfo, infoAnimStats);
                // 经过handleUpdate处理后，如果存在动画结束或者取消的情况，
                // statsFromInfo.isRunning()会变为false
            }
            if (enableLogMore) {
                LogUtils.debug("---- update->updateTarget after updateTransInfo " + infoAnimStats);
            }
            if (!infoAnimStats.isRunning()) {
                int actionMsg = infoAnimStats.cancelCount > infoAnimStats.endCount ? AnimTask.OP_CANCEL : AnimTask.OP_END;
                if (enableLogMore) {
                    LogUtils.debug("--- notifyTransitionEndOrCancel from updateTarget msg=" + actionMsg + ":" + info);
                }
                if (actionMsg == AnimTask.OP_END) {
                    if (enableLogMore) {
                        LogUtils.debug("--- notifyTransitionUpdate before notifyTransitionEnd from updateTarget");
                    }
                    target.animManager.notifyTransitionUpdate(info, info.updateListForNotify);
                }
                // 经过handleUpdate后，如果发现该transitionInfo的动画结束，则会进行通知
                target.animManager.notifyTransitionEndOrCancel(info, TargetHandler.ANIM_MSG_END, actionMsg);
            } else {
                runCount++;
            }
            if (enableLogMore) {
                LogUtils.debug("--- update->after handleUpdate , id=" + info.id
                        , "key=" + info.key
                        , "runCount=" + runCount
                        , "animStartAfterCancel=" + animStartAfterCancel
                        , "targetOpInfo=" + targetOpInfo
                        , "info.startTime=" + info.startTime
                        , "targetOpInfo.time=" + (targetOpInfo != null ? targetOpInfo.sendTime : null)
                        , "statsFromInfo.isRunning=" + infoAnimStats.isRunning()
                        , "statsFromInfo=" + infoAnimStats
                        , "target=" + target
                );
            }
        }
        if (targetOpInfo != null && (animStartAfterCancel == transList.size() || targetOpInfo.isUsed())) {
            mOpMap.remove(target);
        }
        transList.clear();
        if (enableLogMore) {
            LogUtils.debug("--- update->updateTarget finish runCount=" + runCount);
        }
        return runCount > 0;
    }

    // step 5.2
    // trace: Scheduler.update -> Scheduler.updateTarget
    private void updateTransInfo(TransitionInfo info,
                                 AnimOperationInfo opInfo,
                                 @Nullable AnimStats infoAnimStats) {
        if (infoAnimStats == null) {
            infoAnimStats = info.getInfoAnimStats();
        }
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        if (enableLogMore) {
            LogUtils.debug("---- updateTransInfo start " + info + " opInfo:" + opInfo);
        }
        boolean isTransitionStart = info.state == TransitionInfo.START;
        doOperationForUpdateInfoList(info, opInfo, infoAnimStats, info.updateList);
        if (infoAnimStats.isRunning() && infoAnimStats.updateCount > 0) {
            if (enableLogMore) {
                LogUtils.debug("---- updateTransInfo finish " + info);
            }
            if (!isTransitionStart || (!info.hasSendNotifyStart && !info.hasOnStart)) {
                // 对于一个属性，当动画A被cancel后，开始动画B时，且此时没有进入下一帧周期时，
                // transInfo 没有机会在AnimTask中进行通知开始，只能在update周期内进行通知
                // 常见场景：对控件快速按下抬起
                if (enableLogMore) {
                    LogUtils.debug("---- notifyTransitionBegin from updateTransInfo: " + info);
                }
                info.target.animManager.notifyTransitionBegin(info, info.updateList, true);
            } else {
                if (enableLogMore) {
                    LogUtils.debug("---- notifyTransitionUpdate from updateTransInfo:" + info);
                }
                if (info.updateList != null && !info.updateList.isEmpty()) {
                    List<UpdateInfo> updateListForNotify = info.updateListForNotify;
                    if (info.target.shouldCheckValue()) {
                        List<UpdateInfo> updateList = info.updateList;
                        updateListForNotify.clear();
                        // 直接遍历 info.updateList 会影响性能
                        for (UpdateInfo update : updateList) {
                            // 如果 value 处于初始化状态或者属性处于为开始状态（如有delay的场景）则不会
                            if (update.animInfo.op > AnimTask.OP_START
                                    && update.animInfo.op < AnimTask.OP_REUSE &&
                                    AnimValueUtils.isValid(update.animInfo.value)) {
                                updateListForNotify.add(update);
                            }
                        }
                        if (!updateListForNotify.isEmpty()) {
                            if (enableLogMore) {
                                LogUtils.debug("---- notifyTransitionUpdate withCheckValue info.id=" + info.id,
                                        "info.key=" + info.key,
                                        "updateList.size=" + updateListForNotify.size()
                                );
                            }
                        }
                    } else {
                        updateListForNotify.addAll(info.updateList);
                    }
                    info.target.animManager.notifyTransitionUpdate(info, updateListForNotify);
                } else {
                    if (enableLogMore) {
                        LogUtils.debug("---- notifyTransitionUpdate fail updateList is empty " + info);
                    }
                }
            }
        } else {
            if (info.updateListForNotify.isEmpty()) {
                info.updateListForNotify.addAll(info.updateList);
            }
        }
    }

    // step 5.3
    // trace: Scheduler.update -> Scheduler.updateTarget -> Scheduler.handleUpdateTransInfo
    private static boolean handleSetToPropertyOnUpdate(UpdateInfo updateInfo,
                                                       AnimStats statsFromTask,
                                                       AnimStats statsFromInfo) {
        boolean setToSuccess = AnimValueUtils.handleSetToValue(updateInfo);
        if (!setToSuccess) {
            // updateInfo.animInfo.setToValue isInValid, so handle failed
            // 没有异常
            return false;
        }
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        if (AnimTask.isRunning(updateInfo.animInfo.op)) {
            if (enableLogMore) {
                LogUtils.debug("----- setToPropertyOnUpdate start updateInfo p="+updateInfo.property,
                        "id=" + updateInfo.hashCode(),
                        "op=" + updateInfo.animInfo.op,
                        updateInfo);
            }
            statsFromTask.cancelCount++;
            statsFromInfo.cancelCount++;
            updateInfo.setOp(AnimTask.OP_CANCEL);
            TransitionInfo.decreasePrepareCountForDelayAnim(
                    statsFromTask, statsFromInfo,
                    updateInfo, updateInfo.animInfo.op);
            if (enableLogMore) {
                LogUtils.debug("----- setToPropertyOnUpdate finish updateInfo p="+updateInfo.property,
                        "id=" + updateInfo.hashCode(),
                        "op=" + updateInfo.animInfo.op,
                        "task-stats.cancelCount " + statsFromTask.cancelCount,
                        "info-stats.cancelCount " + statsFromInfo.cancelCount,
                        updateInfo);
            }
        }
        return true;
    }

    // step 5.4
    // trace: Scheduler.update -> Scheduler.updateTarget -> Scheduler.handleUpdateTransInfo
    private static void changeRunningPropertyOp(UpdateInfo update, AnimOperationInfo opInfo,
                                                AnimStats statsFromTask, AnimStats statsFromInfo,
                                                IAnimTarget target) {
        byte op = update.animInfo.op;
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        if (enableLogMore) {
            boolean doOp = opInfo.propList == null || opInfo.propList.contains(update.property);
            LogUtils.debug(" |---- before step1 changeRunningPropertyOp doOp " + doOp
                    + " update.property=" + update.property);
        }
        // opInfo.propList == null 表示来自无参数的 FolmeState.cancel() 或者 FolmeState.end()
        if (AnimTask.isRunning(op)
                && opInfo.op != AnimTask.OP_INVALID
                && (opInfo.propList == null || opInfo.propList.contains(update.property))
        ) {
            if (enableLogMore) {
                LogUtils.debug(" |---- step1 changeRunningPropertyOp " + update.property.getName()
                        + "'s op=" + op + " to opInfo.op=" + opInfo.op);
            }
            opInfo.usedCount++;
            if (opInfo.op == AnimTask.OP_END) {
                if (update.animInfo.targetValue != Double.MAX_VALUE) {
                    update.animInfo.value = update.animInfo.targetValue;
                }
                statsFromTask.endCount++;
                statsFromInfo.endCount++;
                update.setTargetValue(target, false);
            } else if (opInfo.op == AnimTask.OP_CANCEL) {
                statsFromTask.cancelCount++;
                statsFromInfo.cancelCount++;
            }
            update.setOp(opInfo.op);
            TransitionInfo.decreasePrepareCountForDelayAnim(
                    statsFromTask,
                    statsFromInfo,
                    update, op);
            if (enableLogMore) {
                LogUtils.debug("----- changeRunningPropertyOp finish update.animInfo.op=" + op,
                        "opInfo=" + opInfo,
                        "task-stats=" + statsFromTask);
            }
        }
    }

    // 通用元操作方法，将target和node放入map中
    private <T extends LinkNode> void addToMap(IAnimTarget target, T node,
                                               Map<IAnimTarget, T> map) {
        T head = map.get(target);
        if (head == null) {
            // 如果target不存在于map中，则将target和node都放入map
            // 新建类操作
            map.put(target, node);
        } else {
            // 如果target已经存在于map中, 则将node添加到target现有info node的末尾
            // 相当于只是新对target新添加一项node
            // 增量类操作
            head.addToTail(node);
        }
    }

    /**
     * 在update后 将run时新加入的未执行的动画信息添加到准备队列 mPrepareTransMap 中
     * @param target
     * @return
     */
    private boolean prepareWaitTransAfterUpdated(IAnimTarget target) {
        boolean enableLogMore = LogUtils.isLogMoreEnable();
        if (enableLogMore) {
            LogUtils.debug("--- update->prepareWaitTransAfterUpdated " + target);
        }
        TransitionInfo info = target.animManager.mWaitState.poll();
        if (info != null) {
            addToMap(info.target, info, mPrepareTransMap);
            if (enableLogMore) {
                LogUtils.debug("--- update->prepareWaitTransAfterUpdated return true " + info);
            }
            return true;
        }
        if (enableLogMore) {
            LogUtils.debug("--- update->prepareWaitTransAfterUpdated return false");
        }
        return false;
    }

    /**
     * 分配动画到合适的动画任务栈中
     * 遍历所有TransitionInfo添加动画任务
     * @param animTasks 所有需要执行的任务动画集合
     * @param maxAnimCountInStack 单个任务栈中的动画执行最大数，等于单线程最大动画数
     * @param maxStackCount 最大任务栈数量，等于动画线程池的子线程数-1（-1是因为第一个任务栈由主线程运行）
     */
    private void assignAnimTaskToStack(List<AnimTask> animTasks, int maxAnimCountInStack, int maxStackCount) {
        // AnimTask会分为若干任务栈（即AnimTask的单向链表），每条任务栈中有若干个AnimTask
        // 每条任务栈对应一个线程
        for (AnimTask newTask : animTasks) {
            if (mTaskStackList.isEmpty()) {
                // 任务栈为空时，直接新开任务栈
                mTaskStackList.add(newTask);
                continue;
            }
            if (mTaskStackList.size() == 1) {
                // 首个任务栈只给主线程用，因此最多不超过200个动画
                AnimTask firstAnimTask = mTaskStackList.get(0);
                int firstStackCount = AnimTask.getAnimCountOfTaskStack(firstAnimTask);
                if (AnimTask.getAnimCountOfTaskStack(firstAnimTask) + newTask.getAnimCount() > AnimTask.MAX_MAIN_THREAD_TASK_SIZE) {
                    mTaskStackList.add(newTask);
                } else {
                    firstAnimTask.addToTail(newTask);
                }
            } else {
                Pair<AnimTask, Integer> minAnimCountStackInfo = getMinAnimCountOfOtherStack();
                AnimTask minAnimCountStack = minAnimCountStackInfo.first;
                int minAnimCount = minAnimCountStackInfo.second;
                if (mTaskStackList.size() <= maxStackCount - 1
                        && minAnimCount + newTask.getAnimCount() > maxAnimCountInStack) {
                    // 当任务栈数量没有超限且 minAnimCountStack 的预计动画总量超出 单栈最大动画数时
                    // 新开任务栈
                    mTaskStackList.add(newTask);
                } else {
                    // 作用是平衡每个线程动画任务栈中的动画数量
                    // 如果新增动画数后符合任务栈容量，则添加进任务栈中
                    minAnimCountStack.addToTail(newTask);
                }
            }
        }
    }

    /**
     * 从mTaskList中得到需要执行动画数最少的那个task
     * @return
     */
    private Pair<AnimTask, Integer> getMinAnimCountOfOtherStack() {
        int min = Integer.MAX_VALUE;
        AnimTask minAnimCountTask = null;
        for (int i = 1; i < mTaskStackList.size(); i++) {
            AnimTask task = mTaskStackList.get(i);
            int totalCount = AnimTask.getAnimCountOfTaskStack(task);
            if (totalCount < min) {
                min = totalCount;
                minAnimCountTask = task;
            }
        }
        return new Pair<>(minAnimCountTask, min);
    }

    int getTotalRunningTransitionCount() {
        int count = 0;
        Set<IAnimTarget> runningTarget = new HashSet<>(mRunningTarget);
        for (IAnimTarget target : runningTarget) {
            count += target.animManager.getRunningTransitionCount();
        }
        return count;
    }

    int getTotalAnimCount() {
        int count = 0;
        Set<IAnimTarget> runningTarget = new HashSet<>(mRunningTarget);
        for (IAnimTarget target : runningTarget) {
            count += target.animManager.getTotalAnimCount();
        }
        return count;
    }

    static class SetToInfo {
        IAnimTarget target;
        AnimState state;
    }
}

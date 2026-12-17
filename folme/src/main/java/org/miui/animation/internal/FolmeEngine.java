package org.miui.animation.internal;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.miui.animation.Folme;
import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.physics.AnimationHandler;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;

public abstract class FolmeEngine {
    public static final long MAX_DELTA = 1000000000 / 60;
    protected static final int MAX_RECORD = 5;
    protected final AnimScheduler mScheduler;
    //private AnimScheduler mSecondaryScheduler;
    protected volatile long mAverageDeltaNanos = MAX_DELTA;
    protected long mLastFrameTimeNanos;
    // 记录5帧内的帧间隔时间
    protected long[] mDeltaRecord = new long[]{0, 0, 0, 0, 0};
    protected int mRecordCount = 0;
    protected volatile boolean mIsRunning;
    protected float mRatio;

    protected FolmeEngine() {
        mScheduler = new AnimScheduler(this);
    }

    public Set<IAnimTarget> getOneShotTargets() {
        return mScheduler.getOneShotTargets();
    }

    public void addToOneShot(IAnimTarget animTarget) {
        mScheduler.addToOneShot(animTarget);
    }

    public void removeFromOneShot(IAnimTarget animTarget) {
        mScheduler.removeFromOneShot(animTarget);
    }

    public void start() {
        startAnim();
    }

    public void end() {
        endAnim();
    }

    protected abstract void stopNextFrame();
    protected abstract void scheduleNextFrame(long delay);

    // work in ui handler
    public boolean doAnimationFrame(long currentTimeNanos) {
        // updateRunningTime 中还包含 平均帧间隔 averageDelta 的计算
        long deltaTNanos = updateRunningTime(currentTimeNanos);
        if (mIsRunning) {
            doAnimOnFrame(currentTimeNanos, deltaTNanos);
        } else {
            mLastFrameTimeNanos = 0;
        }
        return mIsRunning;
    }

    // work in ui handler
    protected void startAnim() {
        boolean enableMainLog = LogUtils.isLogMainEnabled();
        if (enableMainLog) {
            LogUtils.debug("+ FolmeEngine.startAnim");
        }
        if (mIsRunning) {
            if (enableMainLog) {
                LogUtils.debug("+ FolmeEngine.startAnim but isRunning, return");
            }
            return;
        }
        mRatio = Folme.getTimeRatio();
        mIsRunning = true;
        scheduleNextFrame(0);
    }

    // work in ui handler
    protected void endAnim() {
        boolean enableMainLog = LogUtils.isLogMainEnabled();
        if (enableMainLog) {
            LogUtils.debug("- FolmeEngine.endAnim start");
        }
        if (!mIsRunning) {
            if (enableMainLog) {
                LogUtils.debug("- FolmeEngine.endAnim return when runner is not running");
            }
            stopNextFrame();
            return;
        }
        mIsRunning = false;
        stopNextFrame();
        mLastFrameTimeNanos = 0;
        if (enableMainLog) {
            LogUtils.debug("- FolmeEngine.endAnim finish");
        }
    }

    @Deprecated
    public void pendingSetTo(IAnimTarget target, AnimState to) {
        mScheduler.executePendingSetTo(target, to);
    }

    public void toAnim(TransitionInfo info) {
        mScheduler.executeTo(info);
    }

    public void doAnimOnFrame(long frameTime, long deltaTNanos) {
        mScheduler.executeDoAnimOnFrame(frameTime, deltaTNanos);
    }

    public void cancel(IAnimTarget target, AnimState toState) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("+ doCancel with toState");
        }
        target.animManager.notifyRemoveWait();
        TransitionInfo info = target.animManager.getRunningTransInfoByToState(toState);
        if (info != null) {
            mScheduler.setOperation(new AnimOperationInfo(target, AnimTask.OP_CANCEL, null, null));
        }
    }

    // from FolmeState
    public void cancel(IAnimTarget target, String... propertyNames) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("+ doCancel with propertyNames");
        }
        target.animManager.notifyRemoveWait();
        mScheduler.setOperation(new AnimOperationInfo(target, AnimTask.OP_CANCEL, propertyNames, null));
    }

    // from FolmeState
    public void cancel(IAnimTarget target, FloatProperty... properties) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("+ doCancel with properties");
        }
        target.animManager.notifyRemoveWait();
        mScheduler.setOperation(new AnimOperationInfo(target, AnimTask.OP_CANCEL, null, properties));
    }

    public void end(IAnimTarget target, AnimState toState) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("+ doEnd with toState");
        }
        target.animManager.notifyRemoveWait();
        TransitionInfo info = target.animManager.getRunningTransInfoByToState(toState);
        if (info != null) {
            mScheduler.setOperation(new AnimOperationInfo(target, AnimTask.OP_END, null, null));
        }
    }

    // from FolmeState
    public void end(IAnimTarget target, String... propertyNames) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("+ doEnd with propertyNames");
        }
        target.animManager.notifyRemoveWait();
        mScheduler.setOperation(new AnimOperationInfo(target, AnimTask.OP_END, propertyNames, null));
    }

    public void end(IAnimTarget target, FloatProperty... properties) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("+ doEnd with properties");
        }
        target.animManager.notifyRemoveWait();
        mScheduler.setOperation(new AnimOperationInfo(target, AnimTask.OP_END, null, properties));
    }

    /**
     * work in target thread
     * trace: FolmeState.to -> FolmeState.fromTo -> FolmeEngine.fromToState
     */
    public void fromTo(@NonNull final IAnimTarget target,
                       @Nullable final AnimState from,
                       @NonNull final AnimState to,
                       final AnimConfigLink config) {
        final TransitionInfo info = new TransitionInfo(target, from, to, config);
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeEngine fromTo create TransitionInfo " + info);
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG, String.format("start anim=%s", info.getDesignInfo()));
            AnimDebugger.StateDebugInfo debugInfo = AnimDebugger.parseDebugConfig();
            if (debugInfo != null) {
                Log.i(CommonUtils.D_TAG, String.format("debug animstate=%s", debugInfo.state.getDesignInfo()));
                Log.i(CommonUtils.D_TAG, String.format("debug animconfig=%s", debugInfo.config.getDesignInfo()));
                if (AnimDebugger.updateTransitionInfo(debugInfo, info)) {
                    Log.i(CommonUtils.D_TAG, String.format("start updated-anim=%s", info.getDesignInfo()));
                }
            }
        }
        if (target.animManager.prepareAnim(info)) {
            if (target.hasFlags(IAnimTarget.FLAT_ONESHOT)) {
                addToOneShot(target);
            }
            toAnim(info);
        }
    }

    public long getAverageDeltaNanos() {
        return mAverageDeltaNanos;
    }

    private long calculateAverageDelta(long deltaTNanos) {
        long average = average(mDeltaRecord);
        deltaTNanos = average > 0 ? average : deltaTNanos;
        if (deltaTNanos == 0 || deltaTNanos > MAX_DELTA) {
            deltaTNanos = MAX_DELTA;
        }
        return (long) Math.ceil(deltaTNanos / mRatio);
    }

    protected long updateRunningTime(long frameTimeNanos) {
        long deltaTNanos;
        if (mLastFrameTimeNanos == 0) {
            mLastFrameTimeNanos = frameTimeNanos;
            deltaTNanos = 0;
        } else {
            deltaTNanos = frameTimeNanos - mLastFrameTimeNanos;
            mLastFrameTimeNanos = frameTimeNanos;
        }
        int idx = mRecordCount % MAX_RECORD;
        mDeltaRecord[idx] = deltaTNanos;
        mRecordCount++;
        mAverageDeltaNanos = calculateAverageDelta(deltaTNanos);
        long systemFrameDeltaNanos = AnimationHandler.getInstance().getFrameDeltaNanos();
        if (systemFrameDeltaNanos > 0L) {
            mAverageDeltaNanos = systemFrameDeltaNanos;
        }
        return deltaTNanos;
    }

    private long average(long[] array) {
        long total = 0;
        int count = 0;
        for (long a : array) {
            total += a;
            count = a > 0 ? count + 1 : count;
        }
        return count > 0 ? total / count : 0;
    }

}

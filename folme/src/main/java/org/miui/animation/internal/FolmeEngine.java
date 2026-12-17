package org.miui.animation.internal;

import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.miui.animation.Folme;
import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.internal.AnimDebugger;
import org.miui.animation.listener.EngineListener;
import org.miui.animation.physics.AnimationHandler;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.LogUtils;
import org.miui.animation.utils.ObjectPool;

/* loaded from: classes2.dex */
public abstract class FolmeEngine {
    public static final long MAX_DELTA = 16666666;
    protected static final int MAX_RECORD = 5;
    protected volatile boolean mIsRunning;
    protected long mLastFrameTimeNanos;

    @Nullable
    private Set<EngineListener> mPendingAddEngineListener;

    @Nullable
    private Set<EngineListener> mPendingRemoveEngineListener;
    protected float mRatio;
    protected volatile long mAverageDeltaNanos = 16666666;
    protected final long[] mDeltaRecord = {0, 0, 0, 0, 0};
    protected int mRecordCount = 0;

    @NonNull
    private final Set<EngineListener> mEngineListener = new HashSet();
    protected final AnimScheduler mScheduler = new AnimScheduler(this);
    protected final ObjectPool mObjPool = new ObjectPool(this);

    public abstract void scheduleNextFrame(long j);

    public abstract void stopNextFrame();

    public Set<IAnimTarget> getOneShotTargets() {
        return this.mScheduler.getOneShotTargets();
    }

    public void addToOneShot(IAnimTarget iAnimTarget) {
        this.mScheduler.addToOneShot(iAnimTarget);
    }

    public void removeFromOneShot(IAnimTarget iAnimTarget) {
        this.mScheduler.removeFromOneShot(iAnimTarget);
    }

    public ObjectPool getObjPool() {
        return this.mObjPool;
    }

    public void start() {
        startAnim();
    }

    public void waitForAllTaskFinish() {
        waitAnim();
    }

    public void end() {
        endAnim();
    }

    public boolean doAnimationFrame(long j) {
        long jUpdateRunningTime = updateRunningTime(j);
        if (this.mIsRunning) {
            doAnimOnFrame(j, jUpdateRunningTime);
        } else {
            this.mLastFrameTimeNanos = 0L;
        }
        return this.mIsRunning;
    }

    public void startAnim() {
        boolean zIsLogMainEnabled = LogUtils.isLogMainEnabled();
        if (zIsLogMainEnabled) {
            LogUtils.debug("+ FolmeEngine.startAnim", new Object[0]);
        }
        if (this.mIsRunning) {
            if (zIsLogMainEnabled) {
                LogUtils.debug("+ FolmeEngine.startAnim but isRunning, return", new Object[0]);
            }
        } else {
            this.mRatio = Folme.getTimeRatio();
            this.mIsRunning = true;
            Iterator<EngineListener> it = this.mEngineListener.iterator();
            while (it.hasNext()) {
                it.next().onBegin();
            }
            scheduleNextFrame(0L);
        }
    }

    public void waitAnim() {
        boolean zIsLogMainEnabled = LogUtils.isLogMainEnabled();
        if (zIsLogMainEnabled) {
            LogUtils.debug("- FolmeEngine.waitAnim start", new Object[0]);
        }
        this.mIsRunning = false;
        stopNextFrame();
        if (zIsLogMainEnabled) {
            LogUtils.debug("- FolmeEngine.waitAnim finish", new Object[0]);
        }
    }

    public void endAnim() {
        boolean zIsLogMainEnabled = LogUtils.isLogMainEnabled();
        if (zIsLogMainEnabled) {
            LogUtils.debug("- FolmeEngine.endAnim start", new Object[0]);
        }
        this.mLastFrameTimeNanos = 0L;
        if (!this.mIsRunning) {
            if (zIsLogMainEnabled) {
                LogUtils.debug("- FolmeEngine.endAnim return when runner is not running", new Object[0]);
            }
            stopNextFrame();
            Iterator<EngineListener> it = this.mEngineListener.iterator();
            while (it.hasNext()) {
                it.next().onComplete();
            }
            Set<EngineListener> set = this.mPendingRemoveEngineListener;
            if (set != null) {
                Iterator<EngineListener> it2 = set.iterator();
                while (it2.hasNext()) {
                    this.mEngineListener.remove(it2.next());
                }
                this.mPendingRemoveEngineListener.clear();
                this.mPendingRemoveEngineListener = null;
                return;
            }
            return;
        }
        this.mIsRunning = false;
        stopNextFrame();
        if (zIsLogMainEnabled) {
            LogUtils.debug("- FolmeEngine.endAnim finish", new Object[0]);
        }
    }

    @Deprecated
    public void pendingSetTo(IAnimTarget iAnimTarget, AnimState animState) {
        this.mScheduler.executePendingSetTo(iAnimTarget, animState);
    }

    public void toAnim(TransitionInfo transitionInfo) {
        this.mScheduler.executeTo(transitionInfo);
    }

    public void doAnimOnFrame(long j, long j2) {
        Iterator<EngineListener> it = this.mEngineListener.iterator();
        while (it.hasNext()) {
            it.next().onDoFrame(j, j2);
        }
        this.mScheduler.executeDoAnimOnFrame(j, j2);
        Iterator<EngineListener> it2 = this.mEngineListener.iterator();
        while (it2.hasNext()) {
            it2.next().onPostDoFrame(j, j2);
        }
        if (this.mIsRunning) {
            return;
        }
        Iterator<EngineListener> it3 = this.mEngineListener.iterator();
        while (it3.hasNext()) {
            it3.next().onComplete();
        }
        Set<EngineListener> set = this.mPendingRemoveEngineListener;
        if (set != null) {
            Iterator<EngineListener> it4 = set.iterator();
            while (it4.hasNext()) {
                this.mEngineListener.remove(it4.next());
            }
            this.mPendingRemoveEngineListener.clear();
            this.mPendingRemoveEngineListener = null;
        }
    }

    public void cancel(IAnimTarget iAnimTarget, AnimState animState) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("+ doCancel with toState", new Object[0]);
        }
        iAnimTarget.animManager.notifyRemoveWait();
        if (iAnimTarget.animManager.getRunningTransInfoByToState(animState) != null) {
            this.mScheduler.setOperation(new AnimOperationInfo(iAnimTarget, (byte) 4, null, null));
            return;
        }
        TransitionInfo prepareTransInfoByToState = iAnimTarget.animManager.getPrepareTransInfoByToState(animState);
        if (prepareTransInfoByToState != null) {
            iAnimTarget.animManager.cancelPrepareTransition(prepareTransInfoByToState);
        }
    }

    public void cancel(IAnimTarget iAnimTarget, String... strArr) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("+ doCancel with propertyNames", new Object[0]);
        }
        iAnimTarget.animManager.notifyRemoveWait();
        this.mScheduler.setOperation(new AnimOperationInfo(iAnimTarget, (byte) 4, strArr, null));
    }

    public void cancel(IAnimTarget iAnimTarget, FloatProperty... floatPropertyArr) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("+ doCancel with properties", new Object[0]);
        }
        iAnimTarget.animManager.notifyRemoveWait();
        this.mScheduler.setOperation(new AnimOperationInfo(iAnimTarget, (byte) 4, null, floatPropertyArr));
    }

    public void end(IAnimTarget iAnimTarget, AnimState animState) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("+ doEnd with toState", new Object[0]);
        }
        iAnimTarget.animManager.notifyRemoveWait();
        if (iAnimTarget.animManager.getRunningTransInfoByToState(animState) != null) {
            this.mScheduler.setOperation(new AnimOperationInfo(iAnimTarget, (byte) 3, null, null));
            return;
        }
        TransitionInfo prepareTransInfoByToState = iAnimTarget.animManager.getPrepareTransInfoByToState(animState);
        if (prepareTransInfoByToState != null) {
            iAnimTarget.animManager.endPrepareTransition(prepareTransInfoByToState);
        }
    }

    public void end(IAnimTarget iAnimTarget, String... strArr) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("+ doEnd with propertyNames", new Object[0]);
        }
        iAnimTarget.animManager.notifyRemoveWait();
        this.mScheduler.setOperation(new AnimOperationInfo(iAnimTarget, (byte) 3, strArr, null));
    }

    public void end(IAnimTarget iAnimTarget, FloatProperty... floatPropertyArr) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("+ doEnd with properties", new Object[0]);
        }
        iAnimTarget.animManager.notifyRemoveWait();
        this.mScheduler.setOperation(new AnimOperationInfo(iAnimTarget, (byte) 3, null, floatPropertyArr));
    }

    public void fromTo(@NonNull IAnimTarget iAnimTarget, @Nullable AnimState animState, @NonNull AnimState animState2, AnimConfigLink animConfigLink) {
        TransitionInfo transitionInfo = new TransitionInfo(iAnimTarget, animState, animState2, animConfigLink);
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeEngine fromTo create TransitionInfo " + transitionInfo, new Object[0]);
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i("folme_design", String.format("start anim=%s", transitionInfo.getDesignInfo()));
            AnimDebugger.StateDebugInfo debugConfig = AnimDebugger.parseDebugConfig();
            if (debugConfig != null) {
                Log.i("folme_design", String.format("debug animstate=%s", debugConfig.state.getDesignInfo()));
                Log.i("folme_design", String.format("debug animconfig=%s", debugConfig.config.getDesignInfo()));
                if (AnimDebugger.updateTransitionInfo(debugConfig, transitionInfo)) {
                    Log.i("folme_design", String.format("start updated-anim=%s", transitionInfo.getDesignInfo()));
                }
            }
        }
        if (iAnimTarget.animManager.prepareAnim(transitionInfo)) {
            if (iAnimTarget.hasFlags(1L)) {
                addToOneShot(iAnimTarget);
            }
            toAnim(transitionInfo);
        }
    }

    public synchronized void addEngineListener(final EngineListener engineListener) {
        this.mScheduler.execute(new Runnable() { // from class: org.miui.animation.internal.FolmeEngine$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                FolmeEngine.m1287$r8$lambda$WiQH8kXm2wELRuHPZIZujFIx4(FolmeEngine.this, engineListener);
            }
        });
    }

    /* renamed from: $r8$lambda$W-iQH8kXm2wELRuHP-ZIZujFIx4, reason: not valid java name */
    public static /* synthetic */ void m1287$r8$lambda$WiQH8kXm2wELRuHPZIZujFIx4(FolmeEngine folmeEngine, EngineListener engineListener) {
        if (folmeEngine.mIsRunning && !folmeEngine.mEngineListener.contains(engineListener)) {
            engineListener.onBegin();
        }
        folmeEngine.mEngineListener.add(engineListener);
    }

    public synchronized void removeEngineListener(final EngineListener engineListener) {
        this.mScheduler.execute(new Runnable() { // from class: org.miui.animation.internal.FolmeEngine$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                FolmeEngine.$r8$lambda$HgF3rOZnQFLbjL0SRKETrz6D5dA(FolmeEngine.this, engineListener);
            }
        });
    }

    public static /* synthetic */ void $r8$lambda$HgF3rOZnQFLbjL0SRKETrz6D5dA(FolmeEngine folmeEngine, EngineListener engineListener) {
        if (folmeEngine.mEngineListener.contains(engineListener)) {
            if (folmeEngine.mIsRunning) {
                if (folmeEngine.mPendingRemoveEngineListener == null) {
                    folmeEngine.mPendingRemoveEngineListener = new HashSet();
                }
                folmeEngine.mPendingRemoveEngineListener.add(engineListener);
                return;
            }
            folmeEngine.mEngineListener.remove(engineListener);
        }
    }

    public long getAverageDeltaNanos() {
        return this.mAverageDeltaNanos;
    }

    private long calculateAverageDelta(long j) {
        long jAverage = average(this.mDeltaRecord);
        if (jAverage > 0) {
            j = jAverage;
        }
        if (j == 0 || j > 16666666) {
            j = 16666666;
        }
        return (long) Math.ceil(j / this.mRatio);
    }

    public long updateRunningTime(long j) {
        long j2;
        long j3 = this.mLastFrameTimeNanos;
        if (j3 == 0) {
            this.mLastFrameTimeNanos = j;
            j2 = 0;
        } else {
            j2 = j - j3;
            this.mLastFrameTimeNanos = j;
        }
        int i = this.mRecordCount;
        this.mDeltaRecord[i % 5] = j2;
        this.mRecordCount = i + 1;
        this.mAverageDeltaNanos = calculateAverageDelta(j2);
        long frameDeltaNanos = AnimationHandler.getInstance().getFrameDeltaNanos();
        if (frameDeltaNanos > 0) {
            this.mAverageDeltaNanos = frameDeltaNanos;
        }
        return j2;
    }

    private long average(long[] jArr) {
        long j = 0;
        int i = 0;
        for (long j2 : jArr) {
            j += j2;
            if (j2 > 0) {
                i++;
            }
        }
        if (i > 0) {
            return j / i;
        }
        return 0L;
    }
}

package org.miui.animation.internal;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import androidx.annotation.NonNull;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.miui.animation.Folme;
import org.miui.animation.IAnimTarget;
import org.miui.animation.controller.AnimState;
import org.miui.animation.internal.AnimScheduler;
import org.miui.animation.utils.BoostHelper;

@Deprecated
/* loaded from: classes2.dex */
class AsyncAnimScheduler extends AnimScheduler {
    private final Handler mScheduleHandler;
    protected final Map<Integer, TransitionInfo> mTempInfoMap;
    private final HandlerThread mThread;

    public AsyncAnimScheduler(FolmeEngine folmeEngine) {
        super(folmeEngine);
        this.mTempInfoMap = new ConcurrentHashMap();
        HandlerThread handlerThread = new HandlerThread("SubAnimSchedulerThread", ThreadPoolUtil.sThreadPriority);
        this.mThread = handlerThread;
        handlerThread.start();
        this.mScheduleHandler = new ScheduleHandler(handlerThread.getLooper());
    }

    @Override // org.miui.animation.internal.AnimScheduler
    public void destroy() {
        this.mThread.quitSafely();
    }

    @Override // org.miui.animation.internal.AnimScheduler
    public void executePendingSetTo(IAnimTarget iAnimTarget, AnimState animState) {
        AnimScheduler.SetToInfo setToInfo = new AnimScheduler.SetToInfo();
        setToInfo.target = iAnimTarget;
        if (animState.needDuplicate) {
            AnimState animState2 = new AnimState();
            setToInfo.state = animState2;
            animState2.set(animState);
        } else {
            setToInfo.state = animState;
        }
        this.mScheduleHandler.obtainMessage(4, setToInfo).sendToTarget();
    }

    @Override // org.miui.animation.internal.AnimScheduler
    public void executeTo(TransitionInfo transitionInfo) {
        this.mTempInfoMap.put(Integer.valueOf(transitionInfo.id), transitionInfo);
        this.mScheduleHandler.obtainMessage(1, transitionInfo.id, 0).sendToTarget();
    }

    @Override // org.miui.animation.internal.AnimScheduler
    public void executeDoAnimOnFrame(long frameTimeNanos, long deltaTNanos) {
        Message messageObtainMessage = this.mScheduleHandler.obtainMessage();
        messageObtainMessage.what = 3;
        TimeInfo timeInfo = new TimeInfo();
        timeInfo.frameTime = frameTimeNanos;
        timeInfo.deltaT = deltaTNanos;
        messageObtainMessage.obj = timeInfo;
        this.mScheduleHandler.sendMessage(messageObtainMessage);
    }

    @Override // org.miui.animation.internal.AnimScheduler
    public void executeUpdate() {
        Message messageObtainMessage = this.mScheduleHandler.obtainMessage();
        messageObtainMessage.what = 2;
        this.mScheduleHandler.sendMessage(messageObtainMessage);
    }

    @Override // org.miui.animation.internal.AnimScheduler
    public void runAnimTaskOnFrame(long nowNanos, long deltaTNanos, long averageDeltaNanos) {
        if (!BoostHelper.hasBindBigCpu.get() && !BoostHelper.getInstance().isTurboSchedDisabled && Folme.appContext != null) {
            try {
                BoostHelper.getInstance().setTurboSchedActionWithoutBlock(new int[]{this.mThread.getThreadId()}, 3000L, Folme.appContext);
                BoostHelper.hasBindBigCpu.set(true);
            } catch (Exception unused) {
            }
        }
        super.runAnimTaskOnFrame(nowNanos, deltaTNanos, averageDeltaNanos);
    }

    public class ScheduleHandler extends Handler {
        public ScheduleHandler(@NonNull Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(@NonNull Message message) {
            int i = message.what;
            if (i == 1) {
                AsyncAnimScheduler.this.to(AsyncAnimScheduler.this.mTempInfoMap.get(Integer.valueOf(message.arg1)));
            } else if (i == 2) {
                AsyncAnimScheduler.this.update();
            } else if (i == 3) {
                Object obj = message.obj;
                if (obj instanceof TimeInfo) {
                    TimeInfo timeInfo = (TimeInfo) obj;
                    AsyncAnimScheduler.this.doAnimationFrame(timeInfo.frameTime, timeInfo.deltaT);
                }
            } else if (i == 4) {
                AsyncAnimScheduler.this.pendingSetTo((AnimScheduler.SetToInfo) message.obj);
            }
            message.obj = null;
        }
    }

    public class TimeInfo {
        long deltaT;
        long frameTime;

        public TimeInfo() {
        }
    }
}

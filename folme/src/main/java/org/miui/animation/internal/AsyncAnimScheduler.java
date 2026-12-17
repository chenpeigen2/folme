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
import org.miui.animation.utils.BoostHelper;

@Deprecated
class AsyncAnimScheduler extends AnimScheduler {

    private final Handler mScheduleHandler;
    private final HandlerThread mThread;

    protected final Map<Integer, TransitionInfo> mTempInfoMap = new ConcurrentHashMap<>();

    AsyncAnimScheduler(FolmeEngine engine) {
        super(engine);
        mThread = new HandlerThread("SubAnimSchedulerThread", ThreadPoolUtil.sThreadPriority);
        mThread.start();
        mScheduleHandler = new ScheduleHandler(mThread.getLooper());
    }

    public void destroy() {
        mThread.quitSafely();
    }

    @Override
    void executePendingSetTo(IAnimTarget target, AnimState to) {
        SetToInfo info = new SetToInfo();
        info.target = target;
        if (to.needDuplicate) {
            info.state = new AnimState();
            info.state.set(to);
        } else {
            info.state = to;
        }
        mScheduleHandler.obtainMessage(MSG_SET_TO, info).sendToTarget();
    }

    @Override
    void executeTo(TransitionInfo info) {
        mTempInfoMap.put(info.id, info);
        mScheduleHandler.obtainMessage(MSG_TO, info.id, 0)
                .sendToTarget();
    }

    @Override
    void executeDoAnimOnFrame(long frameTimeNanos, long deltaTNanos) {
        Message msg = mScheduleHandler.obtainMessage();
        msg.what = MSG_RUN;
        TimeInfo timeInfo = new TimeInfo();
        timeInfo.frameTime = frameTimeNanos;
        timeInfo.deltaT = deltaTNanos;
        msg.obj = timeInfo;
        mScheduleHandler.sendMessage(msg);
    }

    @Override
    public void executeUpdate() {
        Message msg = mScheduleHandler.obtainMessage();
        msg.what = MSG_UPDATE;
        mScheduleHandler.sendMessage(msg);
    }

    @Override
    protected void runAnimTaskOnFrame(long nowNanos, long deltaTNanos, long averageDeltaNanos) {
        if (!BoostHelper.hasBindBigCpu.get()
                && !BoostHelper.getInstance().isTurboSchedDisabled
                && Folme.appContext != null) {
            int schedulerTid = mThread.getThreadId();
            try {
                BoostHelper.getInstance().setTurboSchedActionWithoutBlock(
                        new int[]{schedulerTid}, 3000, Folme.appContext
                );
                BoostHelper.hasBindBigCpu.set(true);
            } catch (Exception e) {
            }
        }
        super.runAnimTaskOnFrame(nowNanos, deltaTNanos, averageDeltaNanos);
    }

    class ScheduleHandler extends Handler{

        ScheduleHandler(@NonNull Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(@NonNull Message msg) {
            switch (msg.what) {
                case MSG_SET_TO:
                    pendingSetTo((SetToInfo) msg.obj);
                    break;
                case MSG_TO: {
                    int infoId = msg.arg1;
                    TransitionInfo info = mTempInfoMap.get(infoId);
                    to(info);
                }
                    break;
                case MSG_RUN:
                    if (msg.obj instanceof TimeInfo) {
                        TimeInfo timeInfo = (TimeInfo) msg.obj;
                        doAnimationFrame(timeInfo.frameTime, timeInfo.deltaT);
                    }
                    break;
                case MSG_UPDATE:
                    update();
                    break;
                default:
                    break;
            }
            msg.obj = null;
        }
    }


    class TimeInfo {
        long frameTime;
        long deltaT;
    }
}

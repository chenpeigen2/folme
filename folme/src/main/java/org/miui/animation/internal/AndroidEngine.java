package org.miui.animation.internal;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;

import org.miui.animation.Folme;
import org.miui.animation.physics.AnimationHandler;
import org.miui.animation.utils.BoostHelper;
import org.miui.animation.utils.CommonUtils;

/**
 * @hide
 */
public class AndroidEngine extends FolmeEngine implements AnimationHandler.AnimationFrameCallback {

    private static final int MSG_START = 0;
    private static final int MSG_END = 1;

    private static class EngineHandler extends Handler {
        public EngineHandler(@NonNull Looper looper) {
            super(looper);
        }

        public EngineHandler(@NonNull Looper looper, @Nullable Callback callback) {
            super(looper, callback);
        }

        @Override
        public void handleMessage(@NonNull Message msg) {
            switch (msg.what) {
                case MSG_START:
                    AndroidEngine.getInst().startAnim();
                    break;
                case MSG_END:
                    AndroidEngine.getInst().endAnim();
                    break;
                default:
                    break;
            }
        }
    }

    volatile static AndroidEngine sMainInstance;
    volatile static EngineHandler sMainHandler;

    static final ThreadLocal<AndroidEngine> sThreadInstance = new ThreadLocal<AndroidEngine>() {
        @Nullable
        @Override
        protected AndroidEngine initialValue() {
            Looper looper = Looper.myLooper();
            if (looper == null) {
                return null;
            }
            AndroidEngine engine = null;
            if (looper == Folme.getLooper() || Folme.getUiLooperByTid(looper.getThread().getId()) != null) {
                engine = new AndroidEngine();
            }
            return engine;
        }
    };

    public static AndroidEngine getInst() {
        AndroidEngine inst = sThreadInstance.get();
        if (inst == null) {
            inst = sMainInstance;
        }
        return inst;
    }

    static void turboThreadIfNeed(int tid) {
        Map<Integer, Boolean> schedMap = getInst().mScheduler.mAnimTaskSchedMap;
        if (!schedMap.containsKey(tid)
                && !BoostHelper.getInstance().isTurboSchedDisabled
                && Folme.appContext != null) {
            try {
                BoostHelper.getInstance().setTurboSchedActionWithPriority(new int[]{tid}, 1000, Folme.appContext);
                schedMap.put(tid, true);
            } catch (Exception e) {

            }
        }
    }

    private Handler mHandler;

    public AndroidEngine() {
        super();
        Looper looper = Looper.myLooper();
        if (looper == null) {
            return;
        }
        EngineHandler uiHandler = new EngineHandler(looper);
        setHandler(uiHandler);
        if (looper == Looper.getMainLooper()) {
            sMainInstance = this;
            sMainHandler = uiHandler;
        }
    }

    public void setHandler(Handler handler) {
        this.mHandler = handler;
        mScheduler.handler = handler;
    }


    /*
    private AnimScheduler getSecondaryScheduler() {
        if (mSecondaryScheduler == null) {
            mSecondaryScheduler = new AsyncAnimScheduler();
        }
        return mSecondaryScheduler;
    }
     */

    @Override
    protected void stopNextFrame() {
        AnimationHandler.getInstance().removeCallback(this);
    }

    @Override
    protected void scheduleNextFrame(long delay) {
        AnimationHandler.getInstance().addAnimationFrameCallback(this, delay);
    }

    @Override
    public void start() {
        Handler handler = mHandler;
        if (handler != null && handler.getLooper() == Looper.myLooper()) {
            startAnim();
            return;
        }
        if (handler == null) {
            handler = sMainHandler;
        }
        if (handler != null) {
            handler.sendEmptyMessage(MSG_START);
        } else {
            Log.w(CommonUtils.TAG, "AndroidEngine.start handler is null! looper: " + Looper.myLooper());
        }
    }

    @Override
    public void end() {
        Handler handler = mHandler;
        if (handler != null && handler.getLooper() == Looper.myLooper()) {
            endAnim();
            return;
        }
        if (handler == null) {
            handler = sMainHandler;
        }
        if (handler != null) {
            handler.sendEmptyMessage(MSG_END);
        } else {
            Log.w(CommonUtils.TAG, "AndroidEngine.end handler is null! looper: " + Looper.myLooper());
        }
    }

}

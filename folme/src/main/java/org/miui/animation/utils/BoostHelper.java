package org.miui.animation.utils;

import android.content.Context;

import java.util.concurrent.atomic.AtomicBoolean;

//import org.miui.reflect.ReflectionHelper;

@Deprecated
public class BoostHelper {
    private static final String TAG = "Miuix.Boost";
    private static final int BOOST_PRIORITY = -20;
    private static final BoostHelper sInstance = new BoostHelper();

    public static volatile AtomicBoolean hasBindBigCpu = new AtomicBoolean(false);
    public static volatile AtomicBoolean enableBoostBigCpu = new AtomicBoolean(false);
    public static volatile AtomicBoolean hasBoostBigCpu = new AtomicBoolean(false);
    private Class<?> mTurboSchedManagerClass = null;
    private Object mTurboSchedManagerObject = null;
    public boolean isTurboSchedDisabled = false;

    private BoostHelper() {
    }

    public static BoostHelper getInstance() {
        return sInstance;
    }

    private void createManagerClassAndInstance(Context context) throws Exception {
        /*
        mTurboSchedManagerClass = ReflectionHelper.getClass("miui.turbosched.TurboSchedManager");
        mTurboSchedManagerObject = ReflectionHelper.getConstructorInstance(
                mTurboSchedManagerClass,
                new Class[]{Context.class},
                context.getApplicationContext());
         */
    }

    //上中大核 (同步)
    public void setTurboSchedAction(int[] tid, long duration, Context context)
            throws Exception {
        if (mTurboSchedManagerClass == null) {
            createManagerClassAndInstance(context);
        }
        if (mTurboSchedManagerClass == null || mTurboSchedManagerObject == null) {
            isTurboSchedDisabled = true;
            return;
        }
        /*
        ReflectionHelper.invoke(mTurboSchedManagerClass, mTurboSchedManagerObject,
                "setTurboSchedAction", boolean.class,
                new Class[]{Class.forName("[I"), long.class}, tid, duration);
         */
    }

    //上中大核 (异步)
    public void setTurboSchedActionWithoutBlock(int[] tid, long duration, Context context)
            throws Exception {
        if (mTurboSchedManagerClass == null) {
            createManagerClassAndInstance(context);
        }
        if (mTurboSchedManagerClass == null || mTurboSchedManagerObject == null) {
            isTurboSchedDisabled = true;
            return;
        }
        /*
        ReflectionHelper.invoke(mTurboSchedManagerClass, mTurboSchedManagerObject,
                "setTurboSchedActionWithoutBlock", new Class[]{Class.forName("[I"),
                        long.class}, tid, duration);
         */
    }

    //上中大核+提频 (异步)
    public void setTurboSchedActionWithBoostFrequency(int[] tid, long duration, Context context)
            throws Exception {
        if (mTurboSchedManagerClass == null) {
            createManagerClassAndInstance(context);
        }
        if (mTurboSchedManagerClass == null || mTurboSchedManagerObject == null) {
            isTurboSchedDisabled = true;
            return;
        }
        /*
        ReflectionHelper.invoke(mTurboSchedManagerClass, mTurboSchedManagerObject,
                "setTurboSchedActionWithBoostFrequency",
                new Class[]{Class.forName("[I"), long.class},
                tid, duration);
         */
    }

    // 优先调度（异步）
    public void setTurboSchedActionWithPriority(int[] tid, long duration, Context context)
            throws Exception {
        if (mTurboSchedManagerClass == null) {
            createManagerClassAndInstance(context);
        }
        if (mTurboSchedManagerClass == null || mTurboSchedManagerObject == null) {
            isTurboSchedDisabled = true;
            return;
        }
        /*
        ReflectionHelper.invoke(mTurboSchedManagerClass, mTurboSchedManagerObject,
                "setTurboSchedActionWithPriority",
                new Class[]{Class.forName("[I"), long.class},
                tid, duration);
         */
    }

    // 优先调度到小核 (异步)
    public void setTurboSchedActionToLittleCore(int[] tid, long duration, Context context)
            throws Exception {
        if (mTurboSchedManagerClass == null) {
            createManagerClassAndInstance(context);
        }
        if (mTurboSchedManagerClass == null || mTurboSchedManagerObject == null) {
            isTurboSchedDisabled = true;
            return;
        }
        /*
        ReflectionHelper.invoke(mTurboSchedManagerClass, mTurboSchedManagerObject,
                "setTurboSchedActionToLittleCore",
                new Class[]{Class.forName("[I"), long.class},
                tid, duration);
         */
    }

}


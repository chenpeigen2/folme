/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.provider.Settings;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AbsListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import org.miui.animation.controller.FolmeBlink;
import org.miui.animation.controller.FolmeFont;
import org.miui.animation.controller.FolmeHover;
import org.miui.animation.controller.FolmeTouch;
import org.miui.animation.controller.FolmeVisible;
import org.miui.animation.controller.ListViewTouchListener;
import org.miui.animation.controller.StateComposer;
import org.miui.animation.internal.ThreadPoolUtil;
import org.miui.animation.physics.AnimationHandler;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;
import org.miui.animation.utils.ObjectPool;
import org.miui.folme.R;

public class Folme {

    public static final int LOG_OFF = 0x00;
    public static final int LOG_MAIN = 0x01;
    public static final int LOG_MORE = 0x02;
    public static final int LOG_DETAIL = 0x04;
    public static final int LOG_FRAME = 0x08;
    public static final int LOG_DESIGN = 0x10;

    private static volatile Looper sMainUiLooper;
    private static volatile Map<Long, Looper> sUiLooperMap = new ConcurrentHashMap<>();
    private static volatile Map<Long, Handler> sUiHandlerMap = new ConcurrentHashMap<>();

    static {
        ThreadPoolUtil.post(new Runnable() {
            @Override
            public void run() {
                LogUtils.getLogEnableInfo();
            }
        });
        sMainUiLooper = Looper.getMainLooper();
        registerUiLooper(sMainUiLooper);
    }

    private static AtomicReference<Float> sTimeRatio = new AtomicReference<>(1f);

    public static @Nullable Context appContext = null;

    public static void useSystemAnimatorDurationScale(Context context) {
        float scale = Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1.0f);
        sTimeRatio.set(scale);
    }

    public static void setAnimPlayRatio(float ratio) {
        sTimeRatio.set(ratio);
    }

    public static float getTimeRatio() {
        return sTimeRatio.get();
    }

    public static <T> void post(T targetObject, Runnable task) {
        IAnimTarget target = getTarget(targetObject, null);
        if (target != null) {
            target.post(task);
        }
    }

    public interface FontType {
        int MIUI = 0;
        int MITYPE = 1;
        int MITYPE_MONO = 2;
    }

    public interface FontWeight {
        int THIN = 0;
        int EXTRA_LIGHT = 1;
        int LIGHT = 2;
        int NORMAL = 3;
        int REGULAR = 4;
        int MEDIUM = 5;
        int DEMI_BOLD = 6;
        int SEMI_BOLD = 7;
        int BOLD = 8;
        int HEAVY = 9;
    }

    /**
     * 所有线程实例下的 folmeImpl集合
     */
    private static final ConcurrentHashMap<IAnimTarget, FolmeImpl> sImplMap = new ConcurrentHashMap<>();

    private static boolean sEnableSleep = true;
    /**
     * 如果IAnimTarget所属的界面在后台，则IAnimTarget进入sSleepImplMap集合，不参与doFrame的遍历
     */
    private static final ConcurrentHashMap<IAnimTarget, FolmeImpl> sSleepImplMap = new ConcurrentHashMap<>();

    public static Collection<IAnimTarget> getTargets() {
        if (LogUtils.isLogMainEnabled()) {
            int count = 0;
            for (IAnimTarget key : sImplMap.keySet()) {
                if (!key.isValid()) {
                    count++;
                }
            }
            LogUtils.debug("current sImplMap total:" + sImplMap.size(), "invalid count:" + count);
            if (LogUtils.isLogMoreEnable()) {
                printAllTargets();
            }
        }
        return sImplMap.keySet();
    }

    public static synchronized void printAllTargets() {
        StringBuilder stringBuilder = new StringBuilder();
        if (!sImplMap.isEmpty()) {
            stringBuilder.append("Folme targets:\n");
            for (IAnimTarget target : sImplMap.keySet()) {
                stringBuilder.append(String.format("|-- %s\n", target));
            }
        } else {
            stringBuilder.append("Folme has no target now.");
        }
        Log.d(CommonUtils.TAG, stringBuilder.toString());
    }

    public static boolean enableSleep() {
        return sEnableSleep;
    }

    public static IVarFontStyle useVarFontAt(TextView view, int fontType, int initFontWeight) {
        return new FolmeFont().useAt(view, fontType, initFontWeight);
    }

    /**
     * @hide
     */
    public static class FolmeImpl implements IFolme {

        private IStateStyle mState;

        private ITouchStyle mTouch;

        private IVisibleStyle mVisible;

        private IHoverStyle mHover;

        private IBlinkStyle mBlink;

        private IAnimTarget[] mTargets;

        private FolmeImpl(IAnimTarget... targets) {
            mTargets = targets;
            sendToTargetMessage(false);
            performTargetCleanForTooMuchInvalid();
        }

        void clean() {
            if (mTouch != null) {
                mTouch.clean();
            }
            if (mVisible != null) {
                mVisible.clean();
            }
            if (mState != null) {
                mState.clean();
            }
            if (mHover != null) {
                mHover.clean();
            }
            for (IAnimTarget target : mTargets) {
                FolmeFactory.clean(target);
            }
        }

        void end() {
            if (mTouch != null) {
                mTouch.end();
            }
            if (mVisible != null) {
                mVisible.end();
            }
            if (mState != null) {
                mState.end();
            }
            if (mHover != null) {
                mHover.end();
            }
        }

        @Override
        public IHoverStyle hover() {
            if (mHover == null) {
                mHover = new FolmeHover(mTargets);
            }
            return mHover;
        }

        @Override
        public ITouchStyle touch() {
            if (mTouch == null) {
                FolmeTouch touch = new FolmeTouch(mTargets);
                FolmeFont fontStyle = new FolmeFont();
                touch.setFontStyle(fontStyle);
                mTouch = touch;
            }
            return mTouch;
        }

        @Override
        public IVisibleStyle visible() {
            if (mVisible == null) {
                mVisible = new FolmeVisible(mTargets);
            }
            return mVisible;
        }

        @Override
        public IStateStyle state() {
            if (mState == null) {
                mState = StateComposer.composeStyle(mTargets);
            }
            return mState;
        }

        @Override
        public IBlinkStyle blink() {
            if(mBlink==null){
                mBlink=new FolmeBlink(mTargets);
            }
            return mBlink;
        }
    }

    /**
     * 目前为实验类接口，设置Folme全局handler运行的looper
     */
    public static void setLooper(Looper looper) {
        if (sMainUiLooper != null) {
            unregisterUiLooper(sMainUiLooper);
        }
        sMainUiLooper = looper;
        registerUiLooper(sMainUiLooper);
        ObjectPool.createMainHandler(sMainUiLooper);
        //AnimRunner.createMainHandler(sRunLooper);
        AnimationHandler.getInstance().recreateProvider();
    }

    public static Looper getLooper() {
        if (sMainUiLooper == null) {
            sMainUiLooper = Looper.getMainLooper();
            registerUiLooper(sMainUiLooper);
        }
        return sMainUiLooper;
    }

    public static synchronized void registerUiLooper(@NonNull Looper uiLooper) {
        sUiLooperMap.put(uiLooper.getThread().getId(), uiLooper);
        Handler handler = createUiHandler(uiLooper);
        sUiHandlerMap.put(uiLooper.getThread().getId(), handler);
        if (uiLooper == sMainUiLooper) {
            sMainHandler = handler;
        }
    }

    public static synchronized void unregisterUiLooper(@NonNull Looper uiLooper) {
        sUiLooperMap.remove(uiLooper.getThread().getId());
        sUiHandlerMap.remove(uiLooper.getThread().getId());
    }

    public static @Nullable synchronized Looper getUiLooperByTid(long tid) {
        return sUiLooperMap.get(tid);
    }

    /**
     * 目前为实验类接口，设置是否支持AnimTarget在Activity onStop后进入sleep集合，不响应doFrame
     * @param enableSleep 是否开启AnimTarget sleep功能
     */
    public static void setEnableSleep(boolean enableSleep) {
        sEnableSleep = enableSleep;
    }

    public static IStateStyle useValue(Object... targetObj) {
        IFolme folme;
        if (targetObj.length > 0) {
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("Folme.useValue",
                        "targetObj.length=" + targetObj.length,
                        "targetObj[0]=" + targetObj[0],
                        "trace:" + LogUtils.getStackTrace(5)
                        );
            }
            folme = useAt(getTarget(targetObj[0], ValueTarget.sCreator));
        } else {
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("Folme.useValue targetObj.length is 0");
            }
            ValueTarget target = new ValueTarget();
            target.setFlags(IAnimTarget.FLAT_ONESHOT);
            folme = useAt(target);
        }
        return folme.state();
    }

    public static IFolme useAt(IAnimTarget target) {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("Folme.useAt",
                    "target=" + target,
                    "trace:" + LogUtils.getStackTrace(6)
            );
        }
        FolmeImpl mc = sImplMap.get(target);
        if (mc == null) {
            mc = new FolmeImpl(target);
            FolmeImpl prev = sImplMap.putIfAbsent(target, mc);
            if (prev != null) {
                mc = prev;
            }
        }
        return mc;
    }

    public static IFolme useAt(View... views) {
        if (views.length == 0) {
            throw new IllegalArgumentException("useAt can not be applied to empty views array");
        }
        if (views.length == 1) {
            return useAt(Folme.getTarget(views[0], ViewTarget.sCreator));
        }
        IAnimTarget[] targets = new IAnimTarget[views.length];
        FolmeImpl impl = fillTargetArrayAndGetImpl(views, targets);
        if (impl == null) {
            impl = new FolmeImpl(targets);
            for (IAnimTarget target : targets) {
                FolmeImpl prevImpl = sImplMap.put(target, impl);
                if (prevImpl != null) {
                    prevImpl.clean();
                }
            }
        }
        return impl;
    }

    private static FolmeImpl fillTargetArrayAndGetImpl(View[] views, IAnimTarget[] targets) {
        boolean createImpl = false;
        FolmeImpl impl = null;
        for (int i = 0; i < views.length; i++) {
            targets[i] = Folme.getTarget(views[i], ViewTarget.sCreator);
            FolmeImpl cur = sImplMap.get(targets[i]);
            if (impl == null) {
                impl = cur;
            } else if (impl != cur) {
                createImpl = true;
            }
        }
        return createImpl ? null : impl;
    }

    @SafeVarargs
    public static <T> void awake(T... targetObjects) {
        if (!CommonUtils.isArrayEmpty(targetObjects)) {
            for (T targetObject : targetObjects) {
                doAwake(targetObject);
            }
        }
    }

    @SafeVarargs
    public static <T> void sleep(T... targetObjects) {
        if (!CommonUtils.isArrayEmpty(targetObjects)) {
            for (T targetObject : targetObjects) {
                doSleep(targetObject);
            }
        }
    }

    @SafeVarargs
    public static <T> void clean(T... targetObjects) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("Folme.clean targetObjects " + targetObjects + " trace " + Log.getStackTraceString(new Throwable()));
        }
        if (CommonUtils.isArrayEmpty(targetObjects)) {
            for (IAnimTarget target : sImplMap.keySet()) {
                cleanAnimTarget(target);
            }
        } else {
            for (T targetObject : targetObjects) {
                doClean(targetObject);
            }
        }
    }

    public static <T> void end(T... targetObjects) {
        for (T targetObject : targetObjects) {
            IAnimTarget target = getTarget(targetObject, null);
            if (target == null) {
                continue;
            }
            FolmeImpl impl = sImplMap.get(target);
            if (impl != null) {
                impl.end();
            }
        }
    }

    public static void onListViewTouchEvent(AbsListView listView, MotionEvent event) {
        ListViewTouchListener listener = FolmeTouch.getListViewTouchListener(listView);
        if (listener != null) {
            listener.onTouch(listView, event);
        }
    }

    private static <T> void doSleep(T targetObject) {
        IAnimTarget target = getTarget(targetObject, null);
        sleepAnimTarget(target);
    }

    private static void sleepAnimTarget(IAnimTarget target) {
        if (target != null && !target.isSleep()) {
            FolmeImpl impl = sImplMap.remove(target);
            if (impl != null) {
                target.post(new Runnable() {
                    @Override
                    public void run() {
                        target.sleep();
                        sSleepImplMap.put(target, impl);
                    }
                });
            }
        }
    }

    private static <T> void doAwake(T targetObject) {
        IAnimTarget target = getTarget(targetObject, null);
        awakeAnimTarget(target);
    }

    private static void awakeAnimTarget(IAnimTarget target) {
        if (target != null && target.isSleep()) {
            FolmeImpl impl = sSleepImplMap.remove(target);
            if (impl != null) {
                target.post(new Runnable() {
                    @Override
                    public void run() {
                        target.awake();
                        sImplMap.put(target, impl);
                    }
                });
            }
        }
    }

    private static <T> void doClean(T targetObject) {
        IAnimTarget target = getTarget(targetObject, null);
        cleanAnimTarget(target);
    }

    private static void cleanAnimTarget(IAnimTarget target) {
        if (target != null) {
            target.post(new Runnable() {
                @Override
                public void run() {
                    FolmeImpl impl = sImplMap.remove(target);
                    if (impl != null) {
                        impl.clean();
                    }
                }
            });
        }
    }

    public static <T> ValueTarget getValueTarget(T targetObject) {
        return (ValueTarget) getTarget(targetObject, ValueTarget.sCreator);
    }

    public static <T> IAnimTarget getTarget(T targetObject) {
        return (IAnimTarget) getTarget(targetObject, null);
    }

    public static <T> IAnimTarget getTarget(T targetObject, ITargetCreator<T> creator) {
        if (targetObject == null) {
            return null;
        }
        if (targetObject instanceof IAnimTarget) {
            return (IAnimTarget) targetObject;
        }
        for (IAnimTarget target : sImplMap.keySet()) {
            Object obj = target.getTargetObject();
            if (obj != null && obj.equals(targetObject)) {
                return target;
            }
        }
        if (creator != null) {
            IAnimTarget target = creator.createTarget(targetObject);
            if (target != null) {
                useAt(target);
                return target;
            }
        }
        return null;
    }

    /**
     * @hide
     */
    public static void setDraggingState(View view, boolean isDragging) {
        if (isDragging) {
            view.setTag(R.id.miuix_animation_tag_is_dragging, true);
        } else {
            view.setTag(R.id.miuix_animation_tag_is_dragging, null);
        }
    }

    /**
     * @hide
     */
    public static boolean isInDraggingState(View view) {
        return view.getTag(R.id.miuix_animation_tag_is_dragging) != null;
    }

    /**
     * @hide
     */
    public static void getTargets(Collection<IAnimTarget> targets) {
        for (IAnimTarget target : sImplMap.keySet()) {
            if (!target.isValid() || (target.hasFlags(IAnimTarget.FLAT_ONESHOT) && target.isIdle())) {
                Folme.clean(target);
            } else {
                targets.add(target);
            }
        }
    }

    /**
     * @hide
     */
    public static IAnimTarget getTargetById(int id) {
        for (IAnimTarget target : sImplMap.keySet()) {
            if (target.id == id) {
                return target;
            }
        }
        return null;
    }

    private static void clearTargets() {
        // 清理不可用的target和设置为oneshot类型的target
        for (IAnimTarget target : sImplMap.keySet()) {
            if (target.canClear()) {
                Folme.clean(target);
            }
        }
    }

    private static void clearInvalidTargets(List<IAnimTarget> targets) {
        for (IAnimTarget target : targets) {
            if (target.canClearInvalid()) {
                Folme.clean(target);
            }
        }
    }

    private static final int MSG_TARGET = 1;
    private static final long DELAY_TIME = 20000;
    private static final float DEFAULT_FRICTION = 1f / 2.1f;
    private static float DEFAULT_THRESHOLD_VELOCITY = 12.5f;
    private static final double USE_PHY_MIN_VELOCITY = 1000;

    private static final int MSG_TARGET_CLEAN_UI_FREE = 1;
    private static final int MSG_TARGET_CLEAN_DIE_MUCH = 2;
    private static final long DELAY_TIME_MSG_TARGET_CLEAN_UI_FREE = 20000;
    private static final long DELAY_TIME_MSG_TARGET_CLEAN_DIE_MUCH = 1000;
    private static final long THRESHOLD_LIMIT = 1024;    //触发检测的上限

    private static volatile Handler sMainHandler;

    public static @Nullable Handler getMainHandler() {
        return sMainHandler;
    }

    public static Handler getHandler() {
        Handler handler = sUiHandlerMap.get(Thread.currentThread().getId());
        if (handler == null) {
            handler = getMainHandler();
        }
        return handler;
    }

    private static Handler createUiHandler(@NonNull Looper looper) {
        return new Handler(looper) {
            @Override
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case MSG_TARGET_CLEAN_UI_FREE:
                        clearTargets();
                        sendToTargetMessage(true);
                        return;
                    case MSG_TARGET_CLEAN_DIE_MUCH:
                        clearInvalidTargets((List<IAnimTarget>) msg.obj);
                        return;
                }
            }
        };
    }

    private static void sendToTargetMessage(boolean fromAuto) {
        clearTargetMessage(MSG_TARGET_CLEAN_UI_FREE);
        if (fromAuto && LogUtils.isLogMainEnabled()) {
            StringBuilder stringBuilder = new StringBuilder();
            if (!sImplMap.isEmpty()) {
                stringBuilder.append(String.format("Folme.sendToTargetMessage fromAuto=%s count=%d\n", fromAuto, sImplMap.size()));
                for (IAnimTarget target : sImplMap.keySet()) {
                    stringBuilder.append(String.format(" |-exist target=%s\n", target));
                }
            } else {
                stringBuilder.append("Folme.sendToTargetMessage has no target.");
            }
            LogUtils.debug(stringBuilder.toString());
        }
        if (sImplMap.size() > 0) {
            Handler handler = getMainHandler();
            if (handler != null) {
                handler.sendEmptyMessageDelayed(MSG_TARGET_CLEAN_UI_FREE, DELAY_TIME_MSG_TARGET_CLEAN_UI_FREE);
            }
        } else {
            clearTargetMessage(MSG_TARGET_CLEAN_UI_FREE);
        }
    }

    /**
     * 当sImplMap的数量达到 THRESHOLD_LIMIT 阈值，触发回收动作
     * 本次操作会清除无用的target对象
     * 剩余清除请配合使用 target.setFlags(IAnimTarget.FLAT_ONESHOT);同步完成内存优化
     */
    private static void performTargetCleanForTooMuchInvalid() {
        if (sImplMap.size() > 0 && sImplMap.size() % THRESHOLD_LIMIT == 0) {
            ThreadPoolUtil.post(new Runnable() {
                @Override
                public void run() {
                    List<IAnimTarget> targets = new ArrayList<>();
                    for (IAnimTarget key : sImplMap.keySet()) {
                        if (!key.isValid()) {
                            targets.add(key);
                        }
                    }
                    Handler handler = getMainHandler();
                    if (handler != null && targets.size() > 0) {
                        Message message = Message.obtain();
                        message.obj = targets;
                        message.what = MSG_TARGET_CLEAN_DIE_MUCH;

                        handler.sendMessageDelayed(message, DELAY_TIME_MSG_TARGET_CLEAN_DIE_MUCH);
                    }
                }
            });
        }
    }

    private static void clearTargetMessage(int msgTag) {
        Handler handler = getMainHandler();
        if (handler != null) {
            handler.removeMessages(msgTag);
        }
    }

    public static float afterFrictionValue(float value, float range) {
        if (range == 0) {
            return 0;
        }
        float t = value >= 0 ? 1 : -1;
        value = Math.abs(value);
        float per = Math.min(value / range, 1);
        return t * (per * per * per / 3 - per * per + per) * range;
    }

    public static float perFromValue(float now, float from, float to) {
        if (to == from) {
            return 0;
        }
        return (now - from) / (to - from);
    }

    public static float valueFromPer(float per, float from, float to) {
        return from + (to - from) * per;
    }

    public static float getDefaultThresholdVelocity() {
        return DEFAULT_THRESHOLD_VELOCITY;
    }

    public static float getPredictDistance(float velocity) {
        return getPredict(velocity, DEFAULT_FRICTION);
    }

    public static float getPredictDistanceWithFriction(float velocity, float friction, float... thresholdVelocity) {
        if (thresholdVelocity != null && thresholdVelocity.length > 0) {
            return getPredict(velocity, friction, thresholdVelocity[0]);
        } else {
            return getPredict(velocity, friction);
        }
    }

    public static float getPredictDistance(float velocity, float... thresholdVelocity) {
        if (thresholdVelocity != null && thresholdVelocity.length > 0) {
            return getPredict(velocity, DEFAULT_FRICTION, thresholdVelocity[0]);
        } else {
            return getPredict(velocity, DEFAULT_FRICTION);
        }
    }

    public static float getPredictFriction(float startValue, float targetValue, float velocity, float... thresholdVelocity) {
//        if (Math.abs(velocity) < USE_PHY_MIN_VELOCITY) {
//            return -1f;
//        }
        float distance = targetValue - startValue;
        if (velocity * distance <= 0) {
            return -1f;
        }
        float thresholdSpeed = Math.signum(velocity) * Math.abs(getDefaultThresholdVelocity());
        if (thresholdVelocity != null && thresholdVelocity.length > 0) {
            thresholdSpeed = Math.signum(velocity) * Math.abs(thresholdVelocity[0]);
        }

        float friction = (velocity - thresholdSpeed) / (distance * 4.2f);
        return friction;
    }

    private static float getPredict(float velocity, float friction) {
//        if (Math.abs(velocity) < 50) return -1f;
        float _dragLog = friction * -4.2f;
        return -velocity / _dragLog;
    }

    private static float getPredict(float velocity, float friction, float thresholdVelocity) {
        return getPredict(velocity, friction) - getPredict(thresholdVelocity, friction);
    }

    // MIUIHOME use
    public static void setThreadPriority(int priority) {
        try {
            for (Looper looper : sUiLooperMap.values()) {
                Process.setThreadPriority((int) looper.getThread().getId(), priority);
            }
            ThreadPoolUtil.setThreadPriority(priority);
            Log.w(CommonUtils.TAG, "setThreadPriority " + priority + " success");
        } catch (IllegalArgumentException e) {
            Log.w(CommonUtils.TAG, "setThreadPriority " + priority + " failed: " + e);
        } catch (SecurityException e) {
            Log.w(CommonUtils.TAG, "setThreadPriority " + priority + " failed: " + e);
        }
    }

    public static void setLogLevel(int logLevel) {
        LogUtils.setLogLevel(logLevel);
    }
}

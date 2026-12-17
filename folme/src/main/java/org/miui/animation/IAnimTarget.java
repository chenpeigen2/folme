package org.miui.animation;

import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.internal.AnimManager;
import org.miui.animation.internal.NotifyManager;
import org.miui.animation.internal.TargetHandler;
import org.miui.animation.internal.TargetVelocityTracker;
import org.miui.animation.listener.ListenerNotifier;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.physics.EquilibriumChecker;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.internal.FolmeCore;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;

public abstract class IAnimTarget<T> {

    public static final long FLAT_ONESHOT = 1;

    public final TargetHandler handler;

    /**
     * @hide
     */
    public final AnimManager animManager = new AnimManager();
    /**
     * @hide
     */
    NotifyManager notifyManager = new NotifyManager(this);

    static final AtomicInteger sTargetIds = new AtomicInteger(Integer.MAX_VALUE);

    float mDefaultMinVisible = Float.MAX_VALUE;

    Map<Object, Float> mMinVisibleChanges = new ConcurrentHashMap<>();

    long mFlags;

    long mFlagsSetTime;

    boolean mShouldCheckValue = true;

    boolean mIsSleep;

    public final int id = sTargetIds.decrementAndGet();

    final TargetVelocityTracker mTracker = new TargetVelocityTracker();

    public IAnimTarget(@Nullable Looper looper) {
        handler = createHandler(looper);
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("IAnimTarget create with looper! " + looper);
        }
        animManager.setTarget(this);
    }

    public IAnimTarget() {
        handler = createHandler(Looper.myLooper());
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("IAnimTarget create ! ");
        }
        animManager.setTarget(this);
    }

    protected TargetHandler createHandler(Looper looper) {
        Looper myLooper = looper;
        boolean isNoLooper = myLooper == null;
        if (isNoLooper) {
            Looper.prepare();
            myLooper = Looper.myLooper();
        }
        if (Folme.getUiLooperByTid(myLooper.getThread().getId()) == null) {
            if (LogUtils.isLogDetailEnable()) {
                LogUtils.debug("IAnimTarget.createHandler registerUiLooper " + myLooper
                        + " tid " + myLooper.getThread().getId());
            }
            Folme.registerUiLooper(myLooper);
        }
        TargetHandler hl = new TargetHandler(myLooper, this);
        if (isNoLooper) {
            Looper.loop();
        }
        return hl;
    }

    /**
     * @hide
     */
    public ListenerNotifier getNotifier() {
        return notifyManager.getNotifier();
    }

    /**
     * @hide
     */
    public void setToNotify(AnimState state, @Nullable AnimConfigLink configLink) {
        notifyManager.setToNotify(state, configLink);
    }

    public boolean isAnimRunning(FloatProperty... properties) {
        return animManager.isAnimRunning(properties);
    }

    /**
     * @hide
     */
    public boolean allowAnimRun() {
        return true;
    }

    public int getId() {
        return id;
    }

    public void setFlags(long flags) {
        mFlags = flags;
        mFlagsSetTime = SystemClock.elapsedRealtime();
    }

    public boolean isValidFlag() {
        long time = SystemClock.elapsedRealtime() - mFlagsSetTime;
        return time > 3;
    }

    public boolean hasFlags(long flags) {
        return CommonUtils.hasFlags(mFlags, flags);
    }

    public boolean isSleep() {
        return mIsSleep;
    }

    public boolean canClear() {
        return !isValid() ||
                (!animManager.hasAnimSetup()
                        && hasFlags(IAnimTarget.FLAT_ONESHOT)
                        && !isAnimRunning() && isValidFlag());
    }

    public boolean canClearInvalid() {
        return !isValid() && isIdle();
    }

    public boolean isIdle() {
        return !animManager.hasAnimSetup() && !isAnimRunning() && isValidFlag();
    }

    void awake() {
        mIsSleep = false;
    }

    void sleep() {
        mIsSleep = true;
    }

    public float getMinVisibleChange(FloatProperty property) {
        if (!mMinVisibleChanges.containsKey(property)) {
            return getMinVisibleChange(property.getName());
        }
        return getMinVisibleChange((Object) property);
    }

    public float getMinVisibleChange(Object key) {
        Float threshold = mMinVisibleChanges.get(key);
        if (threshold != null) {
            return threshold;
        } else if (mDefaultMinVisible != Float.MAX_VALUE) {
            return mDefaultMinVisible;
        }
        return getDefaultMinVisible();
    }

    public IAnimTarget setDefaultMinVisibleChange(float defaultMinVisible) {
        mDefaultMinVisible = defaultMinVisible;
        return this;
    }

    @Deprecated
    public IAnimTarget setMinVisibleChange(float minVisible, FloatProperty... properties) {
        for (FloatProperty prop : properties) {
            prop.setMinVisibleChange(minVisible);
        }
        return this;
    }

    @Deprecated
    public IAnimTarget setMinVisibleChange(Object key, float minVisible) {
        if (key instanceof FloatProperty) {
            ((FloatProperty) key).setMinVisibleChange(minVisible);
        } else {
            mMinVisibleChanges.put(key, minVisible);
        }
        return this;
    }

    @Deprecated
    public IAnimTarget setMinVisibleChange(float minVisible, String... names) {
        for (String name : names) {
            setMinVisibleChange(name, minVisible);
        }
        return this;
    }

    public final @NonNull UpdateInfo getUpdateInfo(FloatProperty property) {
        return animManager.getUpdateInfo(property);
    }

    public void executeOnInitialized(Runnable task) {
        post(task);
    }

    public boolean isValid() {
        return true;
    }

    public void onFrameEnd(boolean isFinished) {
        // derived class can do something at the end of each frame
    }

    public void getLocationOnScreen(int[] location) {
        location[0] = location[1] = 0;
    }

    public abstract double getDoubleValue(@NonNull FloatProperty property);

    public float getValue(FloatProperty property) {
        T targetObj = getTargetObject();
        if (targetObj != null) {
            return property.getValue(targetObj);
        }
        return Float.MAX_VALUE;
    }

    public final void setValue(final FloatProperty property, final float value) {
        if (handler.isInTargetThread()) {
            doSetValue(property, value);
        } else {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    doSetValue(property, value);
                }
            });
        }
    }

    public void doSetValue(final FloatProperty property, final float value) {
        final T targetObj = getTargetObject();
        if (targetObj != null && Math.abs(value) != Float.MAX_VALUE && !Float.isNaN(value) && !Float.isInfinite(value)) {
            property.setValue(targetObj, value);
        }
    }

    public int getIntValue(IIntValueProperty property) {
        T targetObj = getTargetObject();
        if (targetObj != null) {
            return property.getIntValue(targetObj);
        }
        return Integer.MAX_VALUE;
    }

    public final void setIntValue(final IIntValueProperty property, final int value) {
        if (handler.isInTargetThread()) {
            doSetIntValue(property, value);
        } else {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    doSetIntValue(property, value);
                }
            });
        }
    }

    public void doSetIntValue(final IIntValueProperty property, final int value) {
        final T targetObj = getTargetObject();
        if (targetObj != null && Math.abs(value) != Integer.MAX_VALUE) {
            property.setIntValue(targetObj, value);
        }
    }

    public double getVelocity(FloatProperty property) {
        return animManager.getVelocity(property);
    }

    public double getThresholdVelocity(FloatProperty property) {
        return FolmeCore.getVelocityThreshold();
    }

    public void setVelocity(FloatProperty property, double v) {
        if (v != Float.MAX_VALUE) {
            animManager.setVelocity(property, (float) v);
        }
    }

    /**
     * 向Target提交任务并根据线程情况进行执行
     * 如果执行线程和TargetHandler的线程一致，则直接执行task
     * 如果不一致，则post到TargetHandler中执行以保证线程一致
     * @param task
     */
    public void post(Runnable task) {
        // TODO 是否可以用 handler.isInTargetThread等效替换？待测试验证
        if (handler.isInTargetThread()) {
            task.run();
        } else {
            handler.post(task);
        }
    }

    public void cancelRunningAnim() {
        animManager.cancel();
    }

    public abstract T getTargetObject();

    public abstract void clean();

    public float getDefaultMinVisible() {
        return EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS;
    }

    public boolean shouldUseIntValue(FloatProperty property) {
        return property instanceof IIntValueProperty;
    }

    /**
     * @hide
     */
    public void trackVelocity(FloatProperty property, double value) {
        mTracker.trackVelocity(this, property, value);
    }

    @Override
    public String toString() {
        if (getTargetObject() == this) {
            return  "Value{" + (isValid()?"valid ":"invalid ") + "@" + hashCode() + " self}";
        }
        return "Value{" + (isValid()?"valid ":"invalid ") + getTargetObject() + "}";
    }

    @Override
    protected void finalize() throws Throwable {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("IAnimTarget was destroyed！" + this);
        }
        super.finalize();
    }

    public void enableCheckValue(boolean enable) {
        mShouldCheckValue = enable;
    }

    public boolean shouldCheckValue() {
        return mShouldCheckValue;
    }
}

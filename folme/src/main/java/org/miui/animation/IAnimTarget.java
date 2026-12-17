package org.miui.animation;

import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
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
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;

/* loaded from: classes2.dex */
public abstract class IAnimTarget<T> {
    public static final long FLAT_ONESHOT = 1;
    static final AtomicInteger sTargetIds = new AtomicInteger(Integer.MAX_VALUE);
    public final AnimManager animManager;

    @Nullable
    protected TargetHandler handler;
    public final int id;
    float mDefaultMinVisible;
    long mFlags;
    long mFlagsSetTime;
    boolean mIsSleep;
    Map<Object, Float> mMinVisibleChanges;
    boolean mShouldCheckValue;
    final TargetVelocityTracker mTracker;
    NotifyManager notifyManager;

    public boolean allowAnimRun() {
        return true;
    }

    public abstract void clean();

    public float getDefaultMinVisible() {
        return 1.0f;
    }

    public abstract double getDoubleValue(@NonNull FloatProperty floatProperty);

    public abstract T getTargetObject();

    public double getVelocity(String name) {
        return 0.0d;
    }

    public boolean isValid() {
        return true;
    }

    public void onFrameEnd(boolean isFinished) {
    }

    public void setVelocity(String name, double velocity) {
    }

    public IAnimTarget(@Nullable Looper looper) {
        AnimManager animManager = new AnimManager();
        this.animManager = animManager;
        this.notifyManager = new NotifyManager(this);
        this.mDefaultMinVisible = Float.MAX_VALUE;
        this.mMinVisibleChanges = new ConcurrentHashMap();
        this.mShouldCheckValue = true;
        this.id = sTargetIds.decrementAndGet();
        this.mTracker = new TargetVelocityTracker();
        this.handler = createHandler(looper);
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("IAnimTarget create with looper! " + looper, new Object[0]);
        }
        animManager.setTarget(this);
    }

    public IAnimTarget() {
        AnimManager animManager = new AnimManager();
        this.animManager = animManager;
        this.notifyManager = new NotifyManager(this);
        this.mDefaultMinVisible = Float.MAX_VALUE;
        this.mMinVisibleChanges = new ConcurrentHashMap();
        this.mShouldCheckValue = true;
        this.id = sTargetIds.decrementAndGet();
        this.mTracker = new TargetVelocityTracker();
        this.handler = createHandler(Looper.myLooper());
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("IAnimTarget create ! ", new Object[0]);
        }
        animManager.setTarget(this);
    }

    public TargetHandler createHandler(Looper looper) {
        if (looper == null) {
            Log.w("miuix_anim", "warning!! the AnimTarget has created in a thread without Looper, the animation will do not work!!you should use HandlerThread instead of Thread, trace:" + Log.getStackTraceString(new Throwable()));
            return null;
        }
        if (Folme.getUiLooperByTid(looper.getThread().getId()) == null) {
            if (LogUtils.isLogDetailEnable()) {
                LogUtils.debug("IAnimTarget.createHandler registerUiLooper " + looper + " tid " + looper.getThread().getId(), new Object[0]);
            }
            Folme.registerUiLooper(looper);
        }
        return new TargetHandler(looper, this);
    }

    public ListenerNotifier getNotifier() {
        return this.notifyManager.getNotifier();
    }

    public void setToNotify(AnimState animState, @Nullable AnimConfigLink animConfigLink) {
        this.notifyManager.setToNotify(animState, animConfigLink);
    }

    public boolean isAnimRunning(FloatProperty... floatPropertyArr) {
        return this.animManager.isAnimRunning(floatPropertyArr);
    }

    public int getId() {
        return this.id;
    }

    public void setFlags(long flags) {
        this.mFlags = flags;
        this.mFlagsSetTime = SystemClock.elapsedRealtime();
    }

    public boolean isValidFlag() {
        return SystemClock.elapsedRealtime() - this.mFlagsSetTime > 3;
    }

    public boolean hasFlags(long flags) {
        return CommonUtils.hasFlags(this.mFlags, flags);
    }

    public boolean isSleep() {
        return this.mIsSleep;
    }

    public boolean canClear() {
        if (isValid()) {
            return !this.animManager.hasAnimSetup() && hasFlags(1L) && !isAnimRunning(new FloatProperty[0]) && isValidFlag();
        }
        return true;
    }

    public boolean canClearInvalid() {
        return !isValid() && isIdle();
    }

    public boolean isIdle() {
        return isIdle(false);
    }

    public boolean isIdle(boolean enabled) {
        return enabled ? (this.animManager.hasAnimSetup() || isAnimRunning(new FloatProperty[0])) ? false : true : (this.animManager.hasAnimSetup() || isAnimRunning(new FloatProperty[0]) || !isValidFlag()) ? false : true;
    }

    public void awake() {
        this.mIsSleep = false;
    }

    public void sleep() {
        this.mIsSleep = true;
    }

    public float getMinVisibleChange(FloatProperty floatProperty) {
        if (!this.mMinVisibleChanges.containsKey(floatProperty)) {
            return getMinVisibleChange(floatProperty.getName());
        }
        return getMinVisibleChange((Object) floatProperty);
    }

    public float getMinVisibleChange(Object key) {
        Float f = this.mMinVisibleChanges.get(key);
        if (f != null) {
            return f.floatValue();
        }
        float f2 = this.mDefaultMinVisible;
        return f2 != Float.MAX_VALUE ? f2 : getDefaultMinVisible();
    }

    public IAnimTarget setDefaultMinVisibleChange(float defaultMinVisible) {
        this.mDefaultMinVisible = defaultMinVisible;
        return this;
    }

    @Deprecated
    public IAnimTarget setMinVisibleChange(float minVisible, FloatProperty... floatPropertyArr) {
        for (FloatProperty floatProperty : floatPropertyArr) {
            floatProperty.setMinVisibleChange(minVisible);
        }
        return this;
    }

    @Deprecated
    public IAnimTarget setMinVisibleChange(Object key, float minVisible) {
        if (key instanceof FloatProperty) {
            ((FloatProperty) key).setMinVisibleChange(minVisible);
            return this;
        }
        this.mMinVisibleChanges.put(key, Float.valueOf(minVisible));
        return this;
    }

    @Deprecated
    public IAnimTarget setMinVisibleChange(float minVisible, String... names) {
        for (String str : names) {
            setMinVisibleChange(str, minVisible);
        }
        return this;
    }

    @NonNull
    public final UpdateInfo getUpdateInfo(FloatProperty floatProperty) {
        return this.animManager.getUpdateInfo(floatProperty);
    }

    public void executeOnInitialized(Runnable runnable) {
        post(runnable);
    }

    public void getLocationOnScreen(int[] location) {
        location[1] = 0;
        location[0] = 0;
    }

    public float getValue(FloatProperty floatProperty) {
        T targetObject = getTargetObject();
        if (targetObject != null) {
            return floatProperty.getValue(targetObject);
        }
        return Float.MAX_VALUE;
    }

    public final void setValue(final FloatProperty floatProperty, final float value) {
        TargetHandler handler = getHandler();
        if (handler == null || handler.isInTargetThread()) {
            doSetValue(floatProperty, value);
        } else {
            handler.post(new Runnable() { // from class: org.miui.animation.IAnimTarget.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        IAnimTarget.this.doSetValue(floatProperty, value);
                    } catch (Exception e) {
                        LogUtils.logThread("miuix_anim", "----- setValue onPost Exception:" + Log.getStackTraceString(e));
                    }
                }
            });
        }
    }

    public void doSetValue(FloatProperty floatProperty, float value) {
        T targetObject = getTargetObject();
        if (targetObject == null || Math.abs(value) == Float.MAX_VALUE || Float.isNaN(value) || Float.isInfinite(value)) {
            return;
        }
        floatProperty.setValue(targetObject, value);
    }

    public int getIntValue(IIntValueProperty iIntValueProperty) {
        T targetObject = getTargetObject();
        if (targetObject != null) {
            return iIntValueProperty.getIntValue(targetObject);
        }
        return Integer.MAX_VALUE;
    }

    public final void setIntValue(final IIntValueProperty iIntValueProperty, final int value) {
        TargetHandler handler = getHandler();
        if (handler == null || handler.isInTargetThread()) {
            doSetIntValue(iIntValueProperty, value);
        } else {
            handler.post(new Runnable() { // from class: org.miui.animation.IAnimTarget.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        IAnimTarget.this.doSetIntValue(iIntValueProperty, value);
                    } catch (Exception e) {
                        LogUtils.logThread("miuix_anim", "----- setIntValue onPost Exception:" + Log.getStackTraceString(e));
                    }
                }
            });
        }
    }

    public void doSetIntValue(IIntValueProperty iIntValueProperty, int value) {
        T targetObject = getTargetObject();
        if (targetObject == null || Math.abs(value) == Integer.MAX_VALUE) {
            return;
        }
        iIntValueProperty.setIntValue(targetObject, value);
    }

    public double getVelocity(@Nullable FloatProperty floatProperty) {
        if (floatProperty == null) {
            return 0.0d;
        }
        return this.animManager.getVelocity(floatProperty);
    }

    public double getThresholdVelocity(@NonNull FloatProperty floatProperty) {
        return floatProperty.getMinVisibleChange() * 0.75f * 8.333333f;
    }

    public void setVelocity(FloatProperty floatProperty, double v) {
        if (v != 3.4028234663852886E38d) {
            this.animManager.setVelocity(floatProperty, (float) v);
        }
    }

    @Nullable
    public TargetHandler getHandler() {
        if (this.handler == null) {
            this.handler = createHandler(Looper.myLooper());
        }
        return this.handler;
    }

    public void post(Runnable runnable) {
        TargetHandler handler = getHandler();
        if (handler == null || handler.isInTargetThread()) {
            runnable.run();
        } else {
            handler.post(runnable);
        }
    }

    public void postDelayed(Runnable runnable, long delayMs) {
        TargetHandler handler = getHandler();
        if (handler != null) {
            handler.postDelayed(runnable, delayMs);
        }
    }

    public void removeTask(Runnable runnable) {
        TargetHandler handler = getHandler();
        if (handler != null) {
            handler.removeCallbacks(runnable);
        }
    }

    public void cancelRunningAnim() {
        this.animManager.cancel();
    }

    public boolean shouldUseIntValue(FloatProperty floatProperty) {
        return floatProperty instanceof IIntValueProperty;
    }

    public void trackVelocity(FloatProperty floatProperty, double value) {
        this.mTracker.trackVelocity(this, floatProperty, value);
    }

    public String toString() {
        if (getTargetObject() == this) {
            StringBuilder sb = new StringBuilder();
            sb.append("Value{");
            sb.append(isValid() ? "valid " : "invalid ");
            sb.append("@");
            sb.append(hashCode());
            sb.append(" self}");
            return sb.toString();
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append("Value{");
        sb2.append(isValid() ? "valid " : "invalid ");
        sb2.append(getTargetObject());
        sb2.append("}");
        return sb2.toString();
    }

    public void finalize() throws Throwable {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("IAnimTarget was destroyed！" + this, new Object[0]);
        }
        super.finalize();
    }

    public void enableCheckValue(boolean enable) {
        this.mShouldCheckValue = enable;
    }

    public boolean shouldCheckValue() {
        return this.mShouldCheckValue;
    }
}

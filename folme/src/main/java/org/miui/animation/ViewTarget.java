package org.miui.animation;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Set;
import org.miui.animation.internal.TargetHandler;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.utils.LogUtils;

/* loaded from: classes2.dex */
public class ViewTarget extends IAnimTarget<View> {
    private static volatile Set<ViewProperty> pViewPropertySet = new HashSet();
    public static final ITargetCreator<View> sCreator;
    public static final ITargetCreator<View> sSimpleCreator;
    private WeakReference<Context> mContextRef;
    private Runnable mHandlerInitTask;
    private boolean mIsSimple;
    private LifecycleCallbacks mLifecycleCallbacks;
    private Runnable mRegisterRunnable;
    private ViewLifecycleObserver mViewLifecycleObserver;
    private WeakReference<View> mViewRef;

    static {
        pViewPropertySet.add(ViewProperty.TRANSLATION_X);
        pViewPropertySet.add(ViewProperty.TRANSLATION_Y);
        pViewPropertySet.add(ViewProperty.TRANSLATION_Z);
        pViewPropertySet.add(ViewProperty.SCALE_X);
        pViewPropertySet.add(ViewProperty.SCALE_Y);
        pViewPropertySet.add(ViewProperty.ROTATION);
        pViewPropertySet.add(ViewProperty.ROTATION_X);
        pViewPropertySet.add(ViewProperty.ROTATION_Y);
        pViewPropertySet.add(ViewProperty.X);
        pViewPropertySet.add(ViewProperty.Y);
        pViewPropertySet.add(ViewProperty.Z);
        pViewPropertySet.add(ViewProperty.HEIGHT);
        pViewPropertySet.add(ViewProperty.WIDTH);
        pViewPropertySet.add(ViewProperty.ALPHA);
        pViewPropertySet.add(ViewProperty.AUTO_ALPHA);
        pViewPropertySet.add(ViewProperty.TRANSITION_ALPHA);
        pViewPropertySet.add(ViewProperty.SCROLL_X);
        pViewPropertySet.add(ViewProperty.SCROLL_Y);
        pViewPropertySet.add(ViewProperty.ELEVATION);
        pViewPropertySet.add(ViewProperty.BIG_VIEW_SCALE_X);
        pViewPropertySet.add(ViewProperty.BIG_VIEW_SCALE_Y);
        pViewPropertySet.add(ViewPropertyExt.BACKGROUND);
        pViewPropertySet.add(ViewPropertyExt.FOREGROUND);
        sCreator = new ITargetCreator<View>() { // from class: org.miui.animation.ViewTarget.1
            @Override // org.miui.animation.ITargetCreator
            public IAnimTarget createTarget(@NonNull View targetObject) {
                ViewTarget viewTarget = new ViewTarget(targetObject, targetObject.getHandler() != null ? targetObject.getHandler().getLooper() : null);
                viewTarget.init();
                return viewTarget;
            }
        };
        sSimpleCreator = new ITargetCreator<View>() { // from class: org.miui.animation.ViewTarget.2
            @Override // org.miui.animation.ITargetCreator
            public IAnimTarget createTarget(@NonNull View targetObject) {
                ViewTarget viewTarget = new ViewTarget(targetObject, targetObject.getHandler() != null ? targetObject.getHandler().getLooper() : null);
                viewTarget.mIsSimple = true;
                viewTarget.init();
                return viewTarget;
            }
        };
    }

    public static FloatProperty getFloatProperty(String propertyName) {
        for (ViewProperty viewProperty : pViewPropertySet) {
            if (viewProperty.getName().contentEquals(propertyName)) {
                return viewProperty;
            }
        }
        return null;
    }

    private ViewTarget(View view, @Nullable Looper looper) {
        super(looper);
        this.mHandlerInitTask = new Runnable() { // from class: org.miui.animation.ViewTarget.3
            @Override // java.lang.Runnable
            public void run() {
                View view2 = (View) ViewTarget.this.mViewRef.get();
                if (view2 != null && view2.getHandler() != null) {
                    ViewTarget.this.handler = new TargetHandler(view2.getHandler().getLooper(), ViewTarget.this);
                    if (LogUtils.isLogMainEnabled()) {
                        LogUtils.debug("miuix_anim", "#ViewTarget execute handlerInitTask handler=" + ViewTarget.this.handler + " view=" + view2);
                    }
                }
                ViewTarget.this.mHandlerInitTask = null;
            }
        };
        this.mRegisterRunnable = new Runnable() {
            @Override
            public void run() {
                Runnable initTask = ViewTarget.this.mHandlerInitTask;
                if (initTask != null) {
                    initTask.run();
                }
                View view2 = ViewTarget.this.mViewRef.get();
                if (view2 != null) {
                    ViewTarget.this.registerLifecycle(view2.getContext());
                }
                ViewTarget.this.mRegisterRunnable = null;
            }
        };
        this.mViewRef = new WeakReference<>(view);
        if (Folme.appContext == null) {
            Folme.appContext = view.getContext().getApplicationContext();
        }
    }

    private ViewTarget(View view) {
        this.mHandlerInitTask = new Runnable() { // from class: org.miui.animation.ViewTarget.3
            @Override // java.lang.Runnable
            public void run() {
                View view2 = (View) ViewTarget.this.mViewRef.get();
                if (view2 != null && view2.getHandler() != null) {
                    ViewTarget.this.handler = new TargetHandler(view2.getHandler().getLooper(), ViewTarget.this);
                    if (LogUtils.isLogMainEnabled()) {
                        LogUtils.debug("miuix_anim", "#ViewTarget execute handlerInitTask handler=" + ViewTarget.this.handler + " view=" + view2);
                    }
                }
                ViewTarget.this.mHandlerInitTask = null;
            }
        };
        this.mRegisterRunnable = new Runnable() {
            @Override
            public void run() {
                Runnable initTask = ViewTarget.this.mHandlerInitTask;
                if (initTask != null) {
                    initTask.run();
                }
                View view2 = ViewTarget.this.mViewRef.get();
                if (view2 != null) {
                    ViewTarget.this.registerLifecycle(view2.getContext());
                }
                ViewTarget.this.mRegisterRunnable = null;
            }
        };
        this.mViewRef = new WeakReference<>(view);
        if (Folme.appContext == null) {
            Folme.appContext = view.getContext().getApplicationContext();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void init() {
        View view = this.mViewRef.get();
        if (view != null) {
            if (!this.mIsSimple) {
                if (this.handler == null) {
                    view.post(this.mRegisterRunnable);
                    return;
                } else {
                    this.mRegisterRunnable.run();
                    return;
                }
            }
            this.mRegisterRunnable = null;
            if (this.handler == null) {
                view.post(this.mHandlerInitTask);
            }
        }
    }

    @Override // org.miui.animation.IAnimTarget
    public TargetHandler createHandler(Looper looper) {
        if (looper == null) {
            if (!LogUtils.isLogMainEnabled()) {
                return null;
            }
            Log.w("miuix_anim", "warning!! the ViewTarget has created in a thread without Looper, the animation will do not work!!you should use HandlerThread instead of Thread, trace:" + Log.getStackTraceString(new Throwable()));
            return null;
        }
        if (looper != Looper.getMainLooper() && Folme.getUiLooperByTid(looper.getThread().getId()) == null) {
            if (LogUtils.isLogDetailEnable()) {
                LogUtils.debug("ViewTarget.createHandler registerUiLooper " + looper + " tid " + looper.getThread().getId(), new Object[0]);
            }
            Folme.registerUiLooper(looper);
        }
        return new TargetHandler(looper, this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v0, types: [android.content.Context] */
    /* JADX WARN: Type inference failed for: r3v1, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r3v6, types: [android.content.Context] */
    /* JADX WARN: Type inference failed for: r3v7 */
    /* JADX WARN: Type inference failed for: r3v8 */
    public boolean registerLifecycle(Context context) {
        while (context != null) {
            if (context instanceof LifecycleOwner) {
                this.mContextRef = new WeakReference<>(context);
                if (this.mViewLifecycleObserver == null) {
                    this.mViewLifecycleObserver = new ViewLifecycleObserver();
                }
                ((LifecycleOwner) context).getLifecycle().addObserver(this.mViewLifecycleObserver);
                return true;
            }
            if (context instanceof Activity) {
                this.mContextRef = new WeakReference<>(context);
                if (this.mLifecycleCallbacks == null) {
                    this.mLifecycleCallbacks = new LifecycleCallbacks();
                }
                ((Activity) context).registerActivityLifecycleCallbacks(this.mLifecycleCallbacks);
                return true;
            }
            context = context instanceof ContextWrapper ? ((ContextWrapper) context).getBaseContext() : null;
        }
        return false;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private boolean unRegisterLifecycle(Context context) {
        LifecycleCallbacks lifecycleCallbacks;
        if (context == null) {
            return false;
        }
        if (context instanceof LifecycleOwner) {
            if (this.mViewLifecycleObserver != null) {
                ((LifecycleOwner) context).getLifecycle().removeObserver(this.mViewLifecycleObserver);
            }
            this.mViewLifecycleObserver = null;
            return true;
        }
        if (!(context instanceof Activity) || (lifecycleCallbacks = this.mLifecycleCallbacks) == null) {
            return false;
        }
        ((Activity) context).unregisterActivityLifecycleCallbacks(lifecycleCallbacks);
        this.mLifecycleCallbacks = null;
        return true;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // org.miui.animation.IAnimTarget
    public View getTargetObject() {
        WeakReference<View> weakReference = this.mViewRef;
        if (weakReference == null) {
            return null;
        }
        return weakReference.get();
    }

    @Override // org.miui.animation.IAnimTarget
    public double getDoubleValue(@NonNull FloatProperty floatProperty) {
        View targetObject;
        if (!(floatProperty instanceof ViewProperty) || (targetObject = getTargetObject()) == null) {
            return Double.MAX_VALUE;
        }
        return floatProperty.getValue(targetObject);
    }

    @Override // org.miui.animation.IAnimTarget
    public void clean() {
        executeTask(new Runnable() { // from class: org.miui.animation.ViewTarget$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ViewTarget.this.doClean();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doClean() {
        View view;
        if (isAnimRunning(new FloatProperty[0])) {
            cancelRunningAnim();
        }
        WeakReference<View> weakReference = this.mViewRef;
        if (weakReference != null && (view = weakReference.get()) != null) {
            Runnable runnable = this.mRegisterRunnable;
            if (runnable != null) {
                view.removeCallbacks(runnable);
                this.mRegisterRunnable = null;
            }
            Runnable runnable2 = this.mHandlerInitTask;
            if (runnable2 != null) {
                view.removeCallbacks(runnable2);
                this.mHandlerInitTask = null;
            }
        }
        this.animManager.clear();
        getNotifier().removeListeners();
        WeakReference<Context> weakReference2 = this.mContextRef;
        if (weakReference2 != null) {
            unRegisterLifecycle(weakReference2.get());
        }
    }

    @Override // org.miui.animation.IAnimTarget
    public boolean isValid() {
        WeakReference<View> weakReference = this.mViewRef;
        return (weakReference == null || weakReference.get() == null) ? false : true;
    }

    @Override // org.miui.animation.IAnimTarget
    public void getLocationOnScreen(int[] location) {
        View view = this.mViewRef.get();
        if (view == null) {
            location[1] = Integer.MAX_VALUE;
            location[0] = Integer.MAX_VALUE;
        } else {
            view.getLocationOnScreen(location);
        }
    }

    @Override // org.miui.animation.IAnimTarget
    public void onFrameEnd(boolean isFinished) {
        View view = this.mViewRef.get();
        if (!isFinished || view == null) {
            return;
        }
        view.setTag(R.id.miuix_animation_tag_set_height, null);
        view.setTag(R.id.miuix_animation_tag_set_width, null);
        view.setTag(R.id.miuix_animation_tag_view_hover_corners, Float.valueOf(0.0f));
    }

    @Override // org.miui.animation.IAnimTarget
    public double getVelocity(String name) {
        return getVelocity(getFloatProperty(name));
    }

    @Override // org.miui.animation.IAnimTarget
    public void setVelocity(String name, double velocity) {
        FloatProperty floatProperty = getFloatProperty(name);
        if (floatProperty == null) {
            return;
        }
        setVelocity(floatProperty, velocity);
    }

    @Override // org.miui.animation.IAnimTarget
    public void executeOnInitialized(final Runnable runnable) {
        final View view = this.mViewRef.get();
        if (view != null) {
            if (view.getVisibility() == 8 && !view.isLaidOut() && (view.getWidth() == 0 || view.getHeight() == 0)) {
                post(new Runnable() { // from class: org.miui.animation.ViewTarget.5
                    @Override // java.lang.Runnable
                    public void run() {
                        ViewTarget.this.initLayout(view, runnable);
                    }
                });
            } else {
                post(runnable);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initLayout(View view, Runnable runnable) {
        ViewParent parent = view.getParent();
        if (parent instanceof ViewGroup) {
            int i = R.id.miuix_animation_tag_init_layout;
            view.setTag(i, Boolean.TRUE);
            ViewGroup viewGroup = (ViewGroup) parent;
            int left = viewGroup.getLeft();
            int top = viewGroup.getTop();
            int visibility = view.getVisibility();
            if (visibility == 8) {
                view.setVisibility(4);
            }
            viewGroup.measure(viewGroup.getWidth(), viewGroup.getHeight());
            viewGroup.layout(left, top, viewGroup.getWidth() + left, viewGroup.getHeight() + top);
            view.setVisibility(visibility);
            runnable.run();
            view.setTag(i, null);
        }
    }

    @Override // org.miui.animation.IAnimTarget
    public boolean shouldUseIntValue(FloatProperty floatProperty) {
        if (floatProperty == ViewProperty.WIDTH || floatProperty == ViewProperty.HEIGHT || floatProperty == ViewProperty.SCROLL_X || floatProperty == ViewProperty.SCROLL_Y) {
            return true;
        }
        return super.shouldUseIntValue(floatProperty);
    }

    @Override // org.miui.animation.IAnimTarget
    public boolean allowAnimRun() {
        View targetObject = getTargetObject();
        return (targetObject == null || Folme.isInDraggingState(targetObject)) ? false : true;
    }

    @Override // org.miui.animation.IAnimTarget
    public void post(Runnable runnable) {
        View targetObject = getTargetObject();
        if (targetObject == null) {
            return;
        }
        TargetHandler handler = getHandler();
        if (handler != null && !handler.isInTargetThread() && targetObject.isAttachedToWindow()) {
            targetObject.post(runnable);
        } else {
            executeTask(runnable);
        }
    }

    private void executeTask(Runnable runnable) {
        try {
            runnable.run();
        } catch (Exception e) {
            Log.w("miuix_anim", "ViewTarget.executeTask failed, " + getTargetObject(), e);
        }
    }

    public class ViewLifecycleObserver implements DefaultLifecycleObserver {
        public ViewLifecycleObserver() {
        }

        @Override
        public void onResume(@NonNull LifecycleOwner owner) {
            ViewTarget.this.awakeSelf();
        }

        @Override
        public void onStop(@NonNull LifecycleOwner owner) {
            if (Folme.enableSleep()) {
                ViewTarget.this.sleepSelf();
            }
        }

        @Override
        public void onDestroy(@NonNull LifecycleOwner owner) {
            ViewTarget.this.cleanSelf();
        }
    }

    public class LifecycleCallbacks implements Application.ActivityLifecycleCallbacks {
        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle bundle) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityPaused(@NonNull Activity activity) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityStarted(@NonNull Activity activity) {
        }

        public LifecycleCallbacks() {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityResumed(@NonNull Activity activity) {
            ViewTarget.this.awakeSelf();
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityStopped(@NonNull Activity activity) {
            if (activity.isFinishing() || !Folme.enableSleep()) {
                return;
            }
            ViewTarget.this.sleepSelf();
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityDestroyed(@NonNull Activity activity) {
            ViewTarget.this.cleanSelf();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void awakeSelf() {
        Folme.awake(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sleepSelf() {
        Folme.sleep(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cleanSelf() {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("ViewTarget.cleanSelf isSimple:" + this.mIsSimple + " " + this + LogUtils.getStackTrace(4), new Object[0]);
        }
        View view = this.mViewRef != null ? this.mViewRef.get() : null;
        if (view != null) {
            if (this.mRegisterRunnable != null) {
                view.removeCallbacks(this.mRegisterRunnable);
                this.mRegisterRunnable = null;
            }
            if (this.mHandlerInitTask != null) {
                view.removeCallbacks(this.mHandlerInitTask);
                this.mHandlerInitTask = null;
            }
        }
        WeakReference<Context> weakReference = this.mContextRef;
        if (weakReference != null) {
            unRegisterLifecycle(weakReference.get());
        }
        setCorner(0.0f);
        if (!this.mIsSimple) {
            Folme.clean(this);
        } else {
            clean();
        }
    }

    private void setCorner(float radius) {
        View view = this.mViewRef.get();
        if (view != null) {
            view.setTag(R.id.miuix_animation_tag_view_hover_corners, Float.valueOf(radius));
        }
    }

    @Override // org.miui.animation.IAnimTarget
    public String toString() throws Resources.NotFoundException {
        String resourcePackageName = null;
        StringBuilder sb = new StringBuilder(256);
        View targetObject = getTargetObject();
        sb.append('#');
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(" ");
        sb.append(isValid() ? "valid" : "invalid");
        sb.append(" {");
        int id = targetObject != null ? targetObject.getId() : -1;
        if (id != -1) {
            sb.append(Integer.toHexString(id));
            Resources resources = targetObject.getResources();
            if (id > 0 && (id >>> 24) != 0 && resources != null) {
                int i = (-16777216) & id;
                if (i == 16777216) {
                    resourcePackageName = "android";
                } else if (i == 2130706432) {
                    resourcePackageName = "app";
                } else {
                    try {
                        resourcePackageName = resources.getResourcePackageName(id);
                    } catch (Resources.NotFoundException unused) {
                    }
                }
                String resourceTypeName = resources.getResourceTypeName(id);
                String resourceEntryName = resources.getResourceEntryName(id);
                sb.append(" ");
                sb.append(resourcePackageName);
                sb.append(":");
                sb.append(resourceTypeName);
                sb.append("/");
                sb.append(resourceEntryName);
            }
        } else {
            sb.append("NO_ID");
        }
        sb.append("/");
        if (targetObject != null) {
            sb.append(targetObject.getClass().getName());
        } else {
            sb.append("view reference is not available");
        }
        sb.append("}");
        return "View{" + ((Object) sb) + "}";
    }
}

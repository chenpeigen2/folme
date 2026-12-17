package org.miui.animation;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.OnLifecycleEvent;

import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Set;

import org.miui.animation.internal.TargetHandler;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;

public class ViewTarget extends IAnimTarget<View> {

    private static volatile Set<ViewProperty> pViewPropertySet;

    static {
        pViewPropertySet = new HashSet<>();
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            pViewPropertySet.add(ViewProperty.TRANSITION_ALPHA);
        }
        pViewPropertySet.add(ViewProperty.SCROLL_X);
        pViewPropertySet.add(ViewProperty.SCROLL_Y);
        pViewPropertySet.add(ViewProperty.ELEVATION);
    }

    private WeakReference<View> mViewRef;
    private LifecycleCallbacks mLifecycleCallbacks;
    private ViewLifecycleObserver mViewLifecycleObserver;
    private WeakReference<Context> mContextRef;

    public static FloatProperty getFloatProperty(String propertyName) {
        for (ViewProperty viewProperty : pViewPropertySet) {
            if (viewProperty.getName().contentEquals(propertyName)) {
                return viewProperty;
            }
        }
        return null;
    }

    public static final ITargetCreator<View> sCreator = new ITargetCreator<View>() {
        @Override
        public IAnimTarget createTarget(View targetObject) {
            return new ViewTarget(targetObject);
        }
    };

    private ViewTarget(final View view) {
        super();
        mViewRef = new WeakReference<>(view);
        if (Folme.appContext == null) {
            Folme.appContext = view.getContext().getApplicationContext();
        }
        registerLifecycle(view.getContext());
    }

    @Override
    protected TargetHandler createHandler(Looper looper) {
        Looper viewLooper = looper;
        if (viewLooper == null) {
            viewLooper = Folme.getLooper();
        } else if (viewLooper != Looper.getMainLooper()
                && Folme.getUiLooperByTid(viewLooper.getThread().getId()) == null) {
            // 自动注册其他 ui looper
            if (LogUtils.isLogDetailEnable()) {
                LogUtils.debug("ViewTarget.createHandler registerUiLooper " + viewLooper
                        + " tid " + viewLooper.getThread().getId());
            }
            Folme.registerUiLooper(viewLooper);
        }
        return new TargetHandler(viewLooper, this);
    }

    private boolean registerLifecycle(Context context) {
        while (context != null) {
            if (context instanceof LifecycleOwner) {
                mContextRef = new WeakReference<>(context);
                if (mViewLifecycleObserver == null) {
                    mViewLifecycleObserver = new ViewLifecycleObserver();
                }
                ((LifecycleOwner) context).getLifecycle().addObserver(mViewLifecycleObserver);
                return true;
            } else if (context instanceof Activity) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    mContextRef = new WeakReference<>(context);
                    if (mLifecycleCallbacks == null) {
                        mLifecycleCallbacks = new LifecycleCallbacks();
                    }
                    ((Activity) context).registerActivityLifecycleCallbacks(mLifecycleCallbacks);
                    return true;
                } else {
                    //TODO
                }
                break;
            } else {
                context = (context instanceof ContextWrapper) ?
                        ((ContextWrapper) context).getBaseContext() : // unwrap one level
                        null;
            }
        }
        return false;
    }

    private boolean unRegisterLifecycle(Context context) {
        if (context == null) {
            return false;
        }
        if (context instanceof LifecycleOwner) {
            if (mViewLifecycleObserver != null) {
                ((LifecycleOwner) context).getLifecycle().removeObserver(mViewLifecycleObserver);
            }
            mViewLifecycleObserver = null;
            return true;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && context instanceof Activity) {
            if (mLifecycleCallbacks != null) {
                ((Activity) context).unregisterActivityLifecycleCallbacks(mLifecycleCallbacks);
                mLifecycleCallbacks = null;
                return true;
            }
        } else {
            //TODO
        }
        return false;
    }

    @Override
    public View getTargetObject() {
        return mViewRef.get();
    }

    @Override
    public double getDoubleValue(@NonNull FloatProperty property) {
        if (property instanceof ViewProperty) {
            View view = getTargetObject();
            if (view != null) {
                return property.getValue(view);
            }
        }
        return Double.MAX_VALUE;
    }

    @Override
    public void clean() {
        executeTask(() -> doClean());
    }

    private void doClean() {
        if (isAnimRunning()) {
            cancelRunningAnim();
        }
        animManager.clear();
        getNotifier().removeListeners();
        if (mContextRef != null) {
            unRegisterLifecycle(mContextRef.get());
        }
    }

    @Override
    public boolean isValid() {
        View view = mViewRef.get();
        return view != null;
    }

    @Override
    public void getLocationOnScreen(int[] location) {
        View view = mViewRef.get();
        if (view == null) {
            location[0] = location[1] = Integer.MAX_VALUE;
        } else {
            view.getLocationOnScreen(location);
        }
    }

    @Override
    public void onFrameEnd(boolean isFinished) {
        View view = mViewRef.get();
        if (isFinished && view != null) {
            view.setTag(R.id.miuix_animation_tag_set_height, null);
            view.setTag(R.id.miuix_animation_tag_set_width, null);
            view.setTag(R.id.miuix_animation_tag_view_hover_corners, 0f);
        }
    }

    @Override
    public void executeOnInitialized(final Runnable task) {
        final View view = mViewRef.get();
        if (view != null) {
            if (view.getVisibility() == View.GONE && !view.isLaidOut()
                    && (view.getWidth() == 0 || view.getHeight() == 0)) {
                post(new Runnable() {
                    @Override
                    public void run() {
                        initLayout(view, task);
                    }
                });
            } else {
                post(task);
            }
        }
    }

    private void initLayout(final View view, final Runnable task) {
        ViewParent parent = view.getParent();
        if (parent instanceof ViewGroup) {
            view.setTag(R.id.miuix_animation_tag_init_layout, true);
            ViewGroup vp = (ViewGroup) parent;
            int left = vp.getLeft();
            int top = vp.getTop();
            int visibility = view.getVisibility();
            if (visibility == View.GONE) {
                view.setVisibility(View.INVISIBLE);
            }
            vp.measure(vp.getWidth(), vp.getHeight());
            vp.layout(left, top, left + vp.getWidth(), top + vp.getHeight());
            view.setVisibility(visibility);
            task.run();
            view.setTag(R.id.miuix_animation_tag_init_layout, null);
        }
    }

    @Override
    public boolean shouldUseIntValue(FloatProperty property) {
        if (property == ViewProperty.WIDTH || property == ViewProperty.HEIGHT
                || property == ViewProperty.SCROLL_X || property == ViewProperty.SCROLL_Y) {
            return true;
        }
        return super.shouldUseIntValue(property);
    }

    @Override
    public boolean allowAnimRun() {
        View view = getTargetObject();
        return view != null && !Folme.isInDraggingState(view);
    }

    @Override
    public void post(Runnable task) {
        View view = getTargetObject();
        if (view == null) {
            return;
        }
        if (!handler.isInTargetThread() && view.isAttachedToWindow()) {
            view.post(task);
        } else {
            executeTask(task);
        }
    }

    private void executeTask(Runnable task) {
        try {
            task.run();
        } catch (Exception e) {
            Log.w(CommonUtils.TAG, "ViewTarget.executeTask failed, " + getTargetObject(), e);
        }
    }

    protected class ViewLifecycleObserver implements LifecycleObserver {

        @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
        void onResume() {
            awakeSelf();
        }

        @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
        void onStop() {
            if (Folme.enableSleep()) {
                sleepSelf();
            }
        }

        @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        void onDestroy() {
            cleanSelf();
        }
    }


    protected class LifecycleCallbacks implements Application.ActivityLifecycleCallbacks {

        @Override
        public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {

        }

        @Override
        public void onActivityStarted(@NonNull Activity activity) {

        }

        @Override
        public void onActivityResumed(@NonNull Activity activity) {
            awakeSelf();
        }

        @Override
        public void onActivityPaused(@NonNull Activity activity) {

        }

        @Override
        public void onActivityStopped(@NonNull Activity activity) {
            // 若activity即将destroy，则跳过sleep
            if (!activity.isFinishing() && Folme.enableSleep()) {
                sleepSelf();
            }
        }

        @Override
        public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {

        }

        @Override
        public void onActivityDestroyed(@NonNull Activity activity) {
            cleanSelf();
        }
    }

    private void awakeSelf() {
        Folme.awake(ViewTarget.this);
    }

    private void sleepSelf() {
        Folme.sleep(ViewTarget.this);
    }

    private void cleanSelf() {
        if (mContextRef != null) {
            unRegisterLifecycle(mContextRef.get());
        }
        setCorner(0f);
        Folme.clean(ViewTarget.this);
    }

    private void setCorner(float radius) {
        View view = mViewRef.get();
        if (view != null) {
            view.setTag(R.id.miuix_animation_tag_view_hover_corners, radius);
        }
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder(256);
        View view = getTargetObject();
        out.append('#');
        out.append(Integer.toHexString(System.identityHashCode(this)));
        out.append(" ");
        out.append(isValid() ? "valid" : "invalid");
        out.append(" {");
        final int id = view != null ? view.getId() : View.NO_ID;
        if (id != View.NO_ID) {
            out.append(Integer.toHexString(id));
            final Resources r = view.getResources();
            if (id > 0 && (id >>> 24) != 0 && r != null) {
                try {
                    String pkgname;
                    switch (id&0xff000000) {
                        case 0x7f000000:
                            pkgname="app";
                            break;
                        case 0x01000000:
                            pkgname="android";
                            break;
                        default:
                            pkgname = r.getResourcePackageName(id);
                            break;
                    }
                    String typename = r.getResourceTypeName(id);
                    String entryname = r.getResourceEntryName(id);
                    out.append(" ");
                    out.append(pkgname);
                    out.append(":");
                    out.append(typename);
                    out.append("/");
                    out.append(entryname);
                } catch (Resources.NotFoundException e) {
                }
            }
        } else {
            out.append("NO_ID");
        }
        out.append("/");
        if (view != null) {
            out.append(view.getClass().getName());
        } else {
            out.append("view reference is not available");
        }
        out.append("}");
        return "View{" + out + "}";
    }
}

package org.miui.animation.base;

import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.miui.animation.FolmeEase;
import org.miui.animation.internal.DesignReview;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.EaseManager;
import org.miui.animation.utils.LogUtils;

/* loaded from: classes2.dex */
public class AnimConfig implements DesignReview {
    public static final long FLAG_AUTO_INIT = 8;
    public static final long FLAG_DELTA = 1;
    public static final long FLAG_INIT = 2;
    public static final long FLAG_INT = 4;
    public static final int TINT_ALPHA = 0;
    public static final int TINT_AUTO = -1;
    public static final int TINT_OPAQUE = 1;
    public static final int TINT_REGION_USER_DEFINED = 3;
    public static final EaseManager.EaseStyle sDefEase = FolmeEase.spring(0.95f, 0.35f);
    public long delay;
    public EaseManager.EaseStyle ease;
    public long flags;
    public float fromSpeed;
    public final HashSet<TransitionListener> listeners;

    @Nullable
    private Set<String> mFocusPropertyNames;
    private Looper mObserverLooper;
    private final Map<String, AnimSpecialConfig> mSpecialNameMap;

    @Deprecated
    public long minDuration;
    public boolean startImmediately;
    public Object tag;
    public int tintMode;

    public AnimConfig() {
        this(false);
    }

    public AnimConfig(boolean isSpecial) {
        this.fromSpeed = Float.MAX_VALUE;
        this.startImmediately = true;
        this.mFocusPropertyNames = null;
        this.mObserverLooper = null;
        this.tintMode = -1;
        if (!isSpecial) {
            this.mSpecialNameMap = new HashMap();
            this.listeners = new HashSet<>();
        } else {
            this.mSpecialNameMap = null;
            this.listeners = null;
        }
    }

    public AnimConfig(AnimConfig animConfig) {
        this(false);
        copy(animConfig);
    }

    public void copy(AnimConfig animConfig) {
        if (animConfig == null || animConfig == this) {
            return;
        }
        this.delay = animConfig.delay;
        this.ease = animConfig.ease;
        this.listeners.addAll(animConfig.listeners);
        this.tag = animConfig.tag;
        this.flags = animConfig.flags;
        this.fromSpeed = animConfig.fromSpeed;
        this.startImmediately = animConfig.startImmediately;
        this.minDuration = animConfig.minDuration;
        this.tintMode = animConfig.tintMode;
        addFocusPropertyForComplete(animConfig);
        Map<String, AnimSpecialConfig> map = this.mSpecialNameMap;
        if (map != null) {
            map.clear();
            this.mSpecialNameMap.putAll(animConfig.mSpecialNameMap);
        }
    }

    public void clear() {
        this.delay = 0L;
        this.ease = null;
        this.listeners.clear();
        this.tag = null;
        this.flags = 0L;
        this.fromSpeed = Float.MAX_VALUE;
        this.startImmediately = true;
        this.minDuration = 0L;
        this.tintMode = -1;
        this.mFocusPropertyNames = null;
        Map<String, AnimSpecialConfig> map = this.mSpecialNameMap;
        if (map != null) {
            map.clear();
        }
    }

    public AnimConfig setEase(EaseManager.EaseStyle easeStyle) {
        this.ease = easeStyle;
        return this;
    }

    @Deprecated
    public AnimConfig setEase(int value, float... fArr) {
        EaseManager.EaseStyle style = EaseManager.getStyle(value, fArr);
        this.ease = style;
        if ((style instanceof EaseManager.DurationMotionEaseStyle) && (fArr == null || fArr.length == 0)) {
            style.setFactors(300.0d);
            LogUtils.logThread("miuix_anim", "Folme use warning!! You can't setEase " + FolmeEase.getStyleName(value) + " by style without factors, trace:" + Log.getStackTraceString(new Throwable()));
        }
        return this;
    }

    public AnimConfig setDelay(long delayMs) {
        this.delay = delayMs;
        return this;
    }

    public AnimConfig setFromSpeed(float speed) {
        this.fromSpeed = speed;
        return this;
    }

    public AnimConfig enableStartImmediately(boolean enable) {
        this.startImmediately = enable;
        return this;
    }

    public AnimConfig addListeners(TransitionListener... transitionListenerArr) {
        Collections.addAll(this.listeners, transitionListenerArr);
        return this;
    }

    public AnimConfig setTintMode(int mode) {
        this.tintMode = mode;
        return this;
    }

    public void addFocusPropertyForComplete(String... strArr) {
        if (strArr == null || strArr.length <= 0) {
            return;
        }
        if (this.mFocusPropertyNames == null) {
            this.mFocusPropertyNames = new HashSet();
        }
        this.mFocusPropertyNames.addAll(Arrays.asList(strArr));
    }

    public void addFocusPropertyForComplete(FloatProperty... floatPropertyArr) {
        if (floatPropertyArr == null || floatPropertyArr.length <= 0) {
            return;
        }
        if (this.mFocusPropertyNames == null) {
            this.mFocusPropertyNames = new HashSet();
        }
        for (FloatProperty floatProperty : floatPropertyArr) {
            this.mFocusPropertyNames.add(floatProperty.getName());
        }
    }

    public void clearFocusPropertyForComplete() {
        this.mFocusPropertyNames = null;
    }

    public void addFocusPropertyForComplete(AnimConfig animConfig) {
        if (animConfig.mFocusPropertyNames != null) {
            if (this.mFocusPropertyNames == null) {
                this.mFocusPropertyNames = new HashSet();
            }
            this.mFocusPropertyNames.addAll(animConfig.mFocusPropertyNames);
        }
    }

    public void addSpecialConfigs(AnimConfig animConfig) {
        Map<String, AnimSpecialConfig> map = animConfig.mSpecialNameMap;
        if (map != null) {
            this.mSpecialNameMap.putAll(map);
        }
    }

    public void setObserverLooper(@Nullable Looper looper) {
        this.mObserverLooper = looper;
    }

    public Looper getObserverLooper() {
        return this.mObserverLooper;
    }

    public AnimConfig removeListeners(TransitionListener... transitionListenerArr) {
        if (transitionListenerArr.length == 0) {
            this.listeners.clear();
            return this;
        }
        this.listeners.removeAll(Arrays.asList(transitionListenerArr));
        return this;
    }

    public AnimConfig setTag(Object t) {
        this.tag = t;
        return this;
    }

    public AnimConfig setMinDuration(long md) {
        this.minDuration = md;
        return this;
    }

    public AnimConfig setSpecial(String name, long delay, float... velocity) {
        return setSpecial(name, (EaseManager.EaseStyle) null, delay, velocity);
    }

    public AnimConfig setSpecial(String name, EaseManager.EaseStyle easeStyle, float... velocity) {
        return setSpecial(name, easeStyle, 0L, velocity);
    }

    public AnimConfig setSpecial(String name, EaseManager.EaseStyle easeStyle, long delay, float... velocity) {
        setSpecial(queryAndCreateSpecial(name, true), easeStyle, delay, velocity);
        return this;
    }

    public AnimConfig setSpecial(FloatProperty floatProperty, long delay, float... velocity) {
        return setSpecial(floatProperty, (EaseManager.EaseStyle) null, delay, velocity);
    }

    public AnimConfig setSpecial(FloatProperty floatProperty, EaseManager.EaseStyle easeStyle, float... velocity) {
        setSpecial(floatProperty, easeStyle, -1L, velocity);
        return this;
    }

    public AnimConfig setSpecial(FloatProperty floatProperty, EaseManager.EaseStyle easeStyle, long delay, float... velocity) {
        setSpecial(queryAndCreateSpecial(floatProperty, true), easeStyle, delay, velocity);
        return this;
    }

    public void setSpecial(AnimSpecialConfig animSpecialConfig, EaseManager.EaseStyle easeStyle, long delay, float... velocity) {
        if (easeStyle != null) {
            animSpecialConfig.setEase(easeStyle);
        }
        if (delay > 0) {
            animSpecialConfig.setDelay(delay);
        }
        if (velocity.length > 0) {
            animSpecialConfig.setFromSpeed(velocity[0]);
        }
    }

    public boolean isFocusPropertyForComplete(@NonNull FloatProperty floatProperty) {
        Set<String> set = this.mFocusPropertyNames;
        if (set == null) {
            return false;
        }
        return set.contains(floatProperty.getName());
    }

    public int getFocusPropertyCount() {
        Set<String> set = this.mFocusPropertyNames;
        if (set == null) {
            return 0;
        }
        return set.size();
    }

    public AnimSpecialConfig getSpecialConfig(FloatProperty floatProperty) {
        return queryAndCreateSpecial(floatProperty, false);
    }

    public AnimSpecialConfig queryAndCreateSpecial(FloatProperty floatProperty) {
        return queryAndCreateSpecial(floatProperty, true);
    }

    public AnimSpecialConfig queryAndCreateSpecial(String name) {
        return queryAndCreateSpecial(name, true);
    }

    private AnimSpecialConfig queryAndCreateSpecial(@Nullable FloatProperty floatProperty, boolean create) {
        if (floatProperty == null) {
            return null;
        }
        return queryAndCreateSpecial(floatProperty.getName(), create);
    }

    public AnimSpecialConfig getSpecialConfig(String name) {
        return queryAndCreateSpecial(name, false);
    }

    public AnimConfig setSpecial(FloatProperty floatProperty, AnimSpecialConfig animSpecialConfig) {
        if (animSpecialConfig != null) {
            this.mSpecialNameMap.put(floatProperty.getName(), animSpecialConfig);
            return this;
        }
        this.mSpecialNameMap.remove(floatProperty.getName());
        return this;
    }

    public AnimConfig setSpecial(String name, AnimSpecialConfig animSpecialConfig) {
        if (animSpecialConfig != null) {
            this.mSpecialNameMap.put(name, animSpecialConfig);
            return this;
        }
        this.mSpecialNameMap.remove(name);
        return this;
    }

    public Set<String> getSpecialSet() {
        return this.mSpecialNameMap.keySet();
    }

    private AnimSpecialConfig queryAndCreateSpecial(String name, boolean create) {
        AnimSpecialConfig animSpecialConfig = this.mSpecialNameMap.get(name);
        if (animSpecialConfig != null || !create) {
            return animSpecialConfig;
        }
        AnimSpecialConfig animSpecialConfig2 = new AnimSpecialConfig();
        this.mSpecialNameMap.put(name, animSpecialConfig2);
        return animSpecialConfig2;
    }

    public String toString() {
        return "AnimConfig@" + hashCode() + "{\n\t\tdelay=" + this.delay + ", minDuration=" + this.minDuration + ", ease=" + this.ease + ",\n\t\tfromSpeed=" + this.fromSpeed + ", startImmediately=" + this.startImmediately + ", tintMode=" + this.tintMode + ", tag=" + this.tag + ",\n\t\tflags=" + this.flags + ", listeners=" + this.listeners + ", focusP=" + ((Object) CommonUtils.setToString(this.mFocusPropertyNames)) + ",\n\t\tspecialNameMap=" + ((Object) CommonUtils.mapToString(this.mSpecialNameMap, "    ")) + "\n\t}";
    }

    @Override // org.miui.animation.internal.DesignReview
    public String getDesignInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        sb.append("\"");
        sb.append("ease");
        sb.append("\": ");
        EaseManager.EaseStyle easeStyle = this.ease;
        ArrayList arrayList = null;
        sb.append(easeStyle != null ? easeStyle.getDesignInfo() : null);
        if (this.delay > 0) {
            sb.append(", ");
            sb.append("\"");
            sb.append("delay");
            sb.append("\": ");
            sb.append(this.delay);
        }
        if (!this.mSpecialNameMap.isEmpty()) {
            for (String str : this.mSpecialNameMap.keySet()) {
                if (arrayList == null) {
                    arrayList = new ArrayList(this.mSpecialNameMap.size());
                }
                AnimSpecialConfig animSpecialConfig = this.mSpecialNameMap.get(str);
                if (animSpecialConfig != null && animSpecialConfig.ease != null) {
                    arrayList.add("\"" + str + "\":" + animSpecialConfig.getDesignInfo());
                }
            }
        }
        if (arrayList != null && !arrayList.isEmpty()) {
            sb.append(", ");
            sb.append("\"");
            sb.append("special");
            sb.append("\": ");
            sb.append('{');
            for (int i = 0; i < arrayList.size(); i++) {
                sb.append((String) arrayList.get(i));
                if (i == arrayList.size() - 1) {
                    break;
                }
                sb.append(", ");
            }
            sb.append("}");
        }
        sb.append("}");
        return sb.toString();
    }
}

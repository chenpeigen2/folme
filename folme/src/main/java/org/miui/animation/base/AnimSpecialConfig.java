package org.miui.animation.base;

import android.util.Log;
import org.miui.animation.internal.DesignReview;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.EaseManager;

/* loaded from: classes2.dex */
public class AnimSpecialConfig extends AnimConfig implements DesignReview {
    public boolean hasSetSafeValue;
    public double maxValue;
    public double minValue;

    @Override // org.miui.animation.base.AnimConfig
    @Deprecated
    public AnimSpecialConfig getSpecialConfig(String name) {
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    @Deprecated
    public AnimSpecialConfig getSpecialConfig(FloatProperty floatProperty) {
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    @Deprecated
    public AnimSpecialConfig queryAndCreateSpecial(String name) {
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    @Deprecated
    public AnimSpecialConfig queryAndCreateSpecial(FloatProperty floatProperty) {
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    @Deprecated
    public AnimConfig setSpecial(String name, AnimSpecialConfig animSpecialConfig) {
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    @Deprecated
    public AnimConfig setSpecial(FloatProperty floatProperty, AnimSpecialConfig animSpecialConfig) {
        return this;
    }

    public AnimSpecialConfig() {
        super(true);
    }

    public AnimSpecialConfig setMinAndMax(double min, double max) {
        this.hasSetSafeValue = true;
        if (min > max) {
            this.minValue = max;
            this.maxValue = min;
            return this;
        }
        this.minValue = min;
        this.maxValue = max;
        return this;
    }

    public AnimSpecialConfig setSpecial(long delay, float... velocity) {
        super.setSpecial(this, (EaseManager.EaseStyle) null, delay, velocity);
        return this;
    }

    public AnimSpecialConfig setSpecial(EaseManager.EaseStyle easeStyle, float... velocity) {
        super.setSpecial(this, easeStyle, -1L, velocity);
        return this;
    }

    public AnimSpecialConfig setSpecial(EaseManager.EaseStyle easeStyle, long delay, float... velocity) {
        super.setSpecial(this, easeStyle, delay, velocity);
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    public AnimConfig setSpecial(String name, long delay, float... velocity) {
        super.setSpecial(this, (EaseManager.EaseStyle) null, delay, velocity);
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    public AnimConfig setSpecial(String name, EaseManager.EaseStyle easeStyle, float... velocity) {
        super.setSpecial(this, easeStyle, -1L, velocity);
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    public AnimConfig setSpecial(String name, EaseManager.EaseStyle easeStyle, long delay, float... velocity) {
        super.setSpecial(this, easeStyle, delay, velocity);
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    public AnimConfig setSpecial(FloatProperty floatProperty, long delay, float... velocity) {
        super.setSpecial(this, (EaseManager.EaseStyle) null, delay, velocity);
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    public AnimConfig setSpecial(FloatProperty floatProperty, EaseManager.EaseStyle easeStyle, float... velocity) {
        super.setSpecial(this, easeStyle, -1L, velocity);
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    public AnimConfig setSpecial(FloatProperty floatProperty, EaseManager.EaseStyle easeStyle, long delay, float... velocity) {
        super.setSpecial(this, easeStyle, delay, velocity);
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig
    @Deprecated
    public AnimConfig addListeners(TransitionListener... transitionListenerArr) {
        Log.w("miuix_anim", "warning: AnimSpecialConfig should not use addListeners trace:" + Log.getStackTraceString(new Throwable()));
        return this;
    }

    @Override // org.miui.animation.base.AnimConfig, org.miui.animation.internal.DesignReview
    public String getDesignInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"");
        sb.append("ease");
        sb.append("\": ");
        sb.append(this.ease.getDesignInfo());
        if (this.delay > 0) {
            sb.append(", ");
            sb.append("\"");
            sb.append("delay");
            sb.append("\": ");
            sb.append(this.delay);
        }
        sb.append("}");
        return sb.toString();
    }
}

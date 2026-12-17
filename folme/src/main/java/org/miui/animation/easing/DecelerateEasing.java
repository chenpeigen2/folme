package org.miui.animation.easing;

import org.miui.animation.function.Decelerate;
import org.miui.animation.motion.FunctionMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.ScaleMotion;

/* loaded from: classes2.dex */
public class DecelerateEasing implements SimpleEasing {
    private final double duration;
    private final double factor;

    @Override // org.miui.animation.easing.SimpleEasing
    public double startSpeed() {
        return 0.0d;
    }

    public DecelerateEasing() {
        this(1.0d);
    }

    public DecelerateEasing(double d) {
        if (d <= 0.0d) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.factor = 1.0d;
        this.duration = d;
    }

    public DecelerateEasing(double d, double d2) {
        if (d2 <= 0.0d) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.factor = Math.max(0.0d, d);
        this.duration = d2;
    }

    @Override // org.miui.animation.FolmeEase
    public Motion newMotion() {
        return new ScaleMotion(new FunctionMotion(new Decelerate(this.factor)), 1.0d, this.duration);
    }

    @Override // org.miui.animation.easing.SimpleEasing
    public final double duration() {
        return this.duration;
    }

    public String toString() {
        return "Decelerate(" + this.duration + ")";
    }
}

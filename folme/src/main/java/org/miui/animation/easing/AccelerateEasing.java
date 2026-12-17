package org.miui.animation.easing;

import org.miui.animation.function.Accelerate;
import org.miui.animation.motion.FunctionMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.ScaleMotion;

/* loaded from: classes2.dex */
public class AccelerateEasing implements SimpleEasing {
    private final double duration;
    private final double factor;

    @Override // org.miui.animation.easing.SimpleEasing
    public double startSpeed() {
        return 0.0d;
    }

    public AccelerateEasing() {
        this(1.0d);
    }

    public AccelerateEasing(double duration2) {
        if (duration2 <= 0.0d) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.factor = 1.0d;
        this.duration = duration2;
    }

    public AccelerateEasing(double duration2, double factor2) {
        if (factor2 <= 0.0d) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.factor = Math.max(0.0d, duration2);
        this.duration = factor2;
    }

    @Override // org.miui.animation.FolmeEase
    public Motion newMotion() {
        return new ScaleMotion(new FunctionMotion(new Accelerate(this.factor)), 1.0d, this.duration);
    }

    @Override // org.miui.animation.easing.SimpleEasing
    public final double duration() {
        return this.duration;
    }

    public String toString() {
        return "Accelerate(" + this.duration + ")";
    }
}

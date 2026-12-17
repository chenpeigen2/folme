package org.miui.animation.easing;

import org.miui.animation.FolmeEase;
import org.miui.animation.function.Differentiable;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.PerlinMotion;

public class PerlinEasing implements FolmeEase {
    public static final Differentiable INTERPOLATOR = PerlinMotion.INTERPOLATOR;
    public static final Differentiable INTERPOLATOR2 = PerlinMotion.INTERPOLATOR2;

    private final double duration;
    private final double range;
    private final Differentiable interpolator;

    public PerlinEasing(double duration, double range) {
        this(duration, range, INTERPOLATOR);
    }

    public PerlinEasing(double duration, double range, Differentiable interpolator) {
        this.duration = duration;
        this.range = range;
        this.interpolator = interpolator;
    }

    @Override
    public Motion newMotion() {
        return new PerlinMotion(duration, range, interpolator);
    }
}

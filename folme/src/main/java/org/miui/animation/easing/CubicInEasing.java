package org.miui.animation.easing;

import org.miui.animation.motion.Motion;
import org.miui.animation.motion.PolynomialMotion;
import org.miui.animation.motion.ScaleMotion;

public class CubicInEasing implements SimpleEasing {
    private final double duration;

    public CubicInEasing() {
        this(1.0);
    }

    public CubicInEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new ScaleMotion(new PolynomialMotion(3, 1, 0, 0, 0), 1, duration);
    }

    @Override
    public final double duration() {
        return duration;
    }

    @Override
    public double startSpeed() {
        return 0;
    }

    @Override
    public String toString() {
        return "CubicIn(" + duration + ")";
    }
}

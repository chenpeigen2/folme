package org.miui.animation.easing;

import org.miui.animation.motion.Motion;
import org.miui.animation.motion.PolynomialMotion;
import org.miui.animation.motion.ScaleMotion;

public class QuartOutEasing implements SimpleEasing {
    private final double duration;

    public QuartOutEasing() {
        this(1.0);
    }

    public QuartOutEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new ScaleMotion(new PolynomialMotion(4, -1, 4, -6, 4, 0), 1, duration);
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
        return "QuartOut(" + duration + ")";
    }
}

package org.miui.animation.easing;

import org.miui.animation.motion.DurationMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.UniformLinearMotion;

public class LinearEasing implements SimpleEasing {
    private final double duration;

    public LinearEasing() {
        this(1.0);
    }

    public LinearEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new DurationMotion(new UniformLinearMotion(), duration, true);
    }

    @Override
    public final double duration() {
        return duration;
    }

    @Override
    public double startSpeed() {
        return 1 / duration;
    }

    @Override
    public String toString() {
        return "Linear(" + duration + ")";
    }
}

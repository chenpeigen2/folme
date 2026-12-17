package org.miui.animation.easing;

import org.miui.animation.motion.DurationMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.UniformlyAcceleratedMotion;

public class QuadInEasing implements SimpleEasing {
    private final double duration;

    public QuadInEasing() {
        this(1.0);
    }

    public QuadInEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new DurationMotion(new UniformlyAcceleratedMotion(2 / (duration * duration)), duration, true);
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
        return "QuadIn(" + duration + ")";
    }
}

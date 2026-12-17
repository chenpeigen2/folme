package org.miui.animation.easing;

import org.miui.animation.motion.DurationMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.UniformlyAcceleratedMotion;

public class QuadOutEasing implements SimpleEasing {
    private final double duration;

    public QuadOutEasing() {
        this(1.0);
    }

    public QuadOutEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new DurationMotion(new UniformlyAcceleratedMotion(-2 / (duration * duration)), duration, true);
    }

    @Override
    public final double duration() {
        return duration;
    }

    @Override
    public double startSpeed() {
        return 2 / duration;
    }

    @Override
    public String toString() {
        return "QuadOut(" + duration + ")";
    }
}

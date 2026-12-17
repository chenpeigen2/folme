package org.miui.animation.easing;

import org.miui.animation.function.Accelerate;
import org.miui.animation.motion.FunctionMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.ScaleMotion;

public class AccelerateEasing implements SimpleEasing {
    private final double duration;

    public AccelerateEasing() {
        this(1.0);
    }

    public AccelerateEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new ScaleMotion(new FunctionMotion(new Accelerate()), 1, duration);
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
        return "Accelerate(" + duration + ")";
    }
}

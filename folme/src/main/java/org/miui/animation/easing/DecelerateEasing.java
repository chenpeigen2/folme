package org.miui.animation.easing;

import org.miui.animation.function.Decelerate;
import org.miui.animation.motion.FunctionMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.ScaleMotion;

public class DecelerateEasing implements SimpleEasing {
    private final double duration;

    public DecelerateEasing() {
        this(1.0);
    }

    public DecelerateEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new ScaleMotion(new FunctionMotion(new Decelerate()), 1, duration);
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
        return "Decelerate(" + duration + ")";
    }
}

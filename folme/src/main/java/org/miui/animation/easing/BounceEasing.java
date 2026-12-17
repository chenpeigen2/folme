package org.miui.animation.easing;

import org.miui.animation.function.Bounce;
import org.miui.animation.motion.FunctionMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.ScaleMotion;

public class BounceEasing implements SimpleEasing{
    private final double duration;

    public BounceEasing() {
        this(1.0);
    }

    public BounceEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new ScaleMotion(new FunctionMotion(new Bounce()), 1, duration);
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
        return "Bounce(" + duration + ")";
    }
}

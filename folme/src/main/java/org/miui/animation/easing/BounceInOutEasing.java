package org.miui.animation.easing;

import org.miui.animation.function.BounceInOut;
import org.miui.animation.motion.FunctionMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.ScaleMotion;

public class BounceInOutEasing implements SimpleEasing{
    private final double duration;

    public BounceInOutEasing() {
        this(1.0);
    }

    public BounceInOutEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        return new ScaleMotion(new FunctionMotion(new BounceInOut()), 1, duration);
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
        return "BounceOut(" + duration + ")";
    }
}

package org.miui.animation.easing;

import org.miui.animation.motion.DurationMotion;
import org.miui.animation.motion.MergeMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.UniformlyAcceleratedMotion;

public class QuadInOutEasing implements SimpleEasing {
    private final double duration;

    public QuadInOutEasing() {
        this(1.0);
    }

    public QuadInOutEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        MergeMotion motion = new MergeMotion(2);
        motion.addMotion(new DurationMotion(new UniformlyAcceleratedMotion(4 / (duration * duration)), duration / 2, false));
        motion.addMotion(new DurationMotion(new UniformlyAcceleratedMotion(-4 / (duration * duration)), duration / 2, true));
        return motion;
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
        return "QuadInOut(" + duration + ")";
    }
}

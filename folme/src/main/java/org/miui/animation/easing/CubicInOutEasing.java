package org.miui.animation.easing;

import org.miui.animation.motion.DurationMotion;
import org.miui.animation.motion.MergeMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.PolynomialMotion;
import org.miui.animation.motion.ScaleMotion;

public class CubicInOutEasing implements SimpleEasing {
    private final double duration;

    public CubicInOutEasing() {
        this(1.0);
    }

    public CubicInOutEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        MergeMotion motion = new MergeMotion(2);
        motion.addMotion(new DurationMotion(new PolynomialMotion(3, 1, 0, 0, 0), 1, false));
        motion.addMotion(new DurationMotion(new PolynomialMotion(3, 1, -3, 3, 1), 1, true));
        return new ScaleMotion(motion, 0.5, duration / 2);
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
        return "CubicInOut(" + duration + ")";
    }
}

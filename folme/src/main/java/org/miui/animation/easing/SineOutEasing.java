package org.miui.animation.easing;

import org.miui.animation.motion.DurationMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.SimpleHarmonicMotion;

public class SineOutEasing implements SimpleEasing {
    private final double duration;
    private final double omega;

    public SineOutEasing() {
        this(1.0);
    }

    public SineOutEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
        omega = Math.PI / 2 / duration;
    }

    @Override
    public Motion newMotion() {
        return new DurationMotion(new SimpleHarmonicMotion(1, 0, 1 / omega / omega), duration, true);
    }

    @Override
    public final double duration() {
        return duration;
    }

    @Override
    public double startSpeed() {
        return omega;
    }

    @Override
    public String toString() {
        return "SineOut(" + duration + ")";
    }
}

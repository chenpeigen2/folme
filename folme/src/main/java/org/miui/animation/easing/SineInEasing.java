package org.miui.animation.easing;

import org.miui.animation.motion.DurationMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.SimpleHarmonicMotion;

public class SineInEasing implements SimpleEasing {
    private final double duration;

    public SineInEasing() {
        this(1.0);
    }

    public SineInEasing(double duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.duration = duration;
    }

    @Override
    public Motion newMotion() {
        double omega = Math.PI / 2 / duration;
        return new DurationMotion(new SimpleHarmonicMotion(1, omega * omega, 1 / omega / omega), duration, true);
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
        return "SineIn(" + duration + ")";
    }
}

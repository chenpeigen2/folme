package org.miui.animation.easing;

import org.miui.animation.motion.DampedHarmonicMotion;
import org.miui.animation.motion.Motion;

/**
 * A "spring" easing describes an object that is effected by a spring and an environment damping.
 * The endpoint of a "spring" easing will be given at runtime.
 */
public class SpringEasing implements PhysicalEasing {
    private final double zeta;
    private final double omega;

    public SpringEasing(double damping, double response) {
        if (damping < 0) {
            throw new IllegalArgumentException("damping must not be negative");
        }
        if (response < 0) {
            throw new IllegalArgumentException("response must not be negative");
        }
        zeta = damping;
        omega = 2 * Math.PI / response;
    }

    public final double getZeta() {
        return zeta;
    }

    public final double getOmega() {
        return omega;
    }

    @Override
    public Motion newMotion() {
        return newMotion(0);
    }

    /**
     * Spring easing is special. It has a base that cannot be determined at creating.
     * We should use this method instead of {@link #newMotion()} to create a motion properly.
     */
    public Motion newMotion(double base) {
        return new DampedHarmonicMotion(zeta, omega, base, 0);
    }

    @Override
    public String toString() {
        return "Spring(" + zeta + ", " + omega + ")";
    }
}

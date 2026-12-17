package org.miui.animation.easing;

import org.miui.animation.motion.DampedHarmonicMotion;
import org.miui.animation.motion.Motion;

/**
 * A "springGravity" easing is like a "spring" easing, but has an extra gravity.
 * The endpoint of a "spring_phy" easing will be given at runtime.
 * SpringPhyEasing
 */
public class SpringGravityEasing extends SpringEasing implements PhysicalEasing {
    private final double acceleration;

    public SpringGravityEasing(double damping, double response, double gravity) {
        super(damping, response);
        acceleration = gravity;
    }

    public final double getAcceleration() {
        return acceleration;
    }

    @Override
    public Motion newMotion(double base) {
        return new DampedHarmonicMotion(getZeta(), getOmega(), base, acceleration);
    }

    @Override
    public String toString() {
        return "SpringPhy(" + getZeta() + ", " + getOmega() + ", " + acceleration + ")";
    }
}

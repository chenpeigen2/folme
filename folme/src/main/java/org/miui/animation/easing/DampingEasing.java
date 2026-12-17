package org.miui.animation.easing;

import org.miui.animation.motion.FreeDampedMotion;
import org.miui.animation.motion.Motion;

/**
 * A "damping" easing does not accept a goal. It has no endpoint as well.
 * The finish of a "damping" is only determined by the current speed and the parameters.
 * Also, when a "damping" finishes, it does not stop. Instead, it will run into a stable
 * state that the speed will not change any more.
 */
public class DampingEasing implements PhysicalEasing {
    private final double damping;
    private final double acceleration;

    public DampingEasing(double damping, double acceleration) {
        if (damping < 0) {
            throw new IllegalArgumentException("damping must not be negative");
        }
        this.damping = damping;
        this.acceleration = acceleration;
    }

    public final double getDamping() {
        return damping;
    }

    public final double getAcceleration() {
        return acceleration;
    }

    @Override
    public Motion newMotion() {
        return new FreeDampedMotion(damping, acceleration);
    }

    @Override
    public String toString() {
        return "Damping(" + damping + ", " + acceleration + ")";
    }
}

package org.miui.animation.easing;

import org.miui.animation.motion.AndroidDampedHarmonicMotion;
import org.miui.animation.motion.Motion;

public class AndroidSpringGravityEasing extends SpringGravityEasing implements PhysicalEasing {
    public AndroidSpringGravityEasing(double damping, double response, double gravity) {
        super(damping, response, gravity);
    }

    @Override
    public Motion newMotion(double base) {
        return new AndroidDampedHarmonicMotion(getZeta(), getOmega(), base, getAcceleration());
    }
}

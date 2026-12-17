package org.miui.animation.easing;

import org.miui.animation.motion.AndroidDampedHarmonicMotion;
import org.miui.animation.motion.Motion;

public class AndroidSpringEasing extends SpringEasing implements PhysicalEasing {
    public AndroidSpringEasing(double damping, double response) {
        super(damping, response);
    }

    @Override
    public Motion newMotion(double base) {
        return new AndroidDampedHarmonicMotion(getZeta(), getOmega(), base, 0);
    }
}

package org.miui.animation.easing;

import org.miui.animation.motion.AndroidFreeDampedMotion;
import org.miui.animation.motion.Motion;

public class AndroidDampingEasing extends DampingEasing implements PhysicalEasing {
    public AndroidDampingEasing(double damping, double acceleration) {
        super(damping, acceleration);
    }

    @Override
    public Motion newMotion() {
        return new AndroidFreeDampedMotion(getDamping(), getAcceleration());
    }
}

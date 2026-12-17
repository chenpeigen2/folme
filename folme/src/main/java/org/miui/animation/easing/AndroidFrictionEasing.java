package org.miui.animation.easing;

import androidx.annotation.NonNull;

public class AndroidFrictionEasing extends AndroidDampingEasing implements PhysicalEasing {
    public AndroidFrictionEasing(double friction) {
        super(friction, 0);
    }

    @NonNull
    @Override
    public String toString() {
        return "Friction(" + getDamping() + ")";
    }
}

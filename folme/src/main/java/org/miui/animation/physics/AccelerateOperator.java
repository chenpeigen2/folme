package org.miui.animation.physics;

import org.miui.animation.utils.CommonUtils;

public class AccelerateOperator implements PhysicsOperator {

    public void getParameters(double[] factors, double[] params) {
        double acc = factors[0];
        params[0] = acc * CommonUtils.UNIT_SECOND;
    }

    @Override
    public double updateVelocity(double velocity, double p0, double p1, double deltaT, double... factors) {
        // p0, accelerate
        return velocity + p0 * deltaT;
    }
}

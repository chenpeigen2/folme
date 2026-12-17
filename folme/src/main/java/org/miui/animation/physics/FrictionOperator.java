package org.miui.animation.physics;

public class FrictionOperator implements PhysicsOperator {

    @Override
    public void getParameters(double[] factors, double[] params) {
        double friction = factors[0];
        params[0] = 1 - Math.pow(Math.E, friction * -4.2f);
    }

    @Override
    public double updateVelocity(double velocity, double p0, double p1, double deltaT, double... factors) {
        // p0, friction
        return velocity * Math.pow(1 - p0, deltaT);
    }
}

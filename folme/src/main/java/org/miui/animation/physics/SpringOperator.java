package org.miui.animation.physics;

public class SpringOperator implements PhysicsOperator {

    double[] params;

    public SpringOperator() {}

    @Deprecated
    public double updateVelocity(double velocity, float deltaT, float... factors) {
        if (params == null) {
            return velocity;
        }
        double[] doubleFactors = new double[factors.length];
        for (int i = 0; i < factors.length; i++) {
            doubleFactors[i] = factors[i];
        }
        return updateVelocity(velocity, params[0], params[1], deltaT, doubleFactors);
    }

    @Override
    public void getParameters(double[] factors, double[] params) {
        double damping = factors[0];
        double response = factors[1];
        double mass = factors.length >= 3 ? factors[2] : 1.0;
        params[0] = Math.pow(2 * Math.PI / response, 2) * mass; // tension
//        params[1] = 4 * Math.PI * damp / response; // damping
        params[1] = Math.min(4 * Math.PI * damping * mass / response, 60D) ;
    }

    @Override
    public double updateVelocity(double velocity, double p1, double p2, double deltaT, double... factors) {
        // p1, tension, p2, damping
        double targetValue = factors[0];
        double curValue = factors[1];
        velocity *= 1 - p2 * deltaT;
        return velocity + (float)(p1 * (targetValue - curValue) * deltaT);
    }
}

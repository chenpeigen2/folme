package org.miui.animation.physics;

public interface PhysicsOperator {

    @Deprecated
    default void getParameters(float[] factors, double[] params) {
        double[] dFactors = new double[factors.length];
        for (int i = 0; i < factors.length; i++) {
            dFactors[i] = factors[i];
        }
        getParameters(dFactors, params);
    }

    void getParameters(double[] factors, double[] params);

    double updateVelocity(double velocity, double p1, double p2, double deltaT, double... factors);
}

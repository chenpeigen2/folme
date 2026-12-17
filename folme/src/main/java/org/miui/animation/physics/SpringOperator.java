package org.miui.animation.physics;

import org.miui.animation.internal.AnimData;

public class SpringOperator implements PhysicsOperator {
    private static final double EPSILON = 1.0E-9d;
    double[] params;

    @Deprecated
    public double updateVelocity(double velocity, float deltaT, float... factors) {
        if (this.params == null) {
            return velocity;
        }
        double[] dArr = new double[factors.length];
        for (int i = 0; i < factors.length; i++) {
            dArr[i] = factors[i];
        }
        double[] dArr2 = this.params;
        return updateVelocity(velocity, dArr2[0], dArr2[1], deltaT, dArr);
    }

    @Override
    public void getParameters(double[] factors, double[] params) {
        double damping = factors[0];
        double response = factors[1] > EPSILON ? factors[1] : EPSILON;
        double omega = (2.0d * Math.PI) / response;
        double mass = factors.length >= 3 && factors[2] > EPSILON ? factors[2] : 1.0d;
        params[0] = omega * omega * mass;
        params[1] = 2.0d * omega * damping * mass;
        if (params.length >= 3) {
            if (damping > 1.0d) {
                params[2] = omega * Math.sqrt((damping * damping) - 1.0d);
            } else if (damping >= 0.0d && damping < 1.0d) {
                params[2] = omega * Math.sqrt(1.0d - (damping * damping));
            } else {
                params[2] = 0.0d;
            }
        }
    }

    public static void updateValues(AnimData animData, double damping, double dampingTerm, double omegaD, double dt, boolean isProgress) {
        double target = isProgress ? 1.0d : animData.targetValue;
        double current = isProgress ? animData.progress : animData.value;
        double velocity = animData.velocity;
        double displacement = current - target;
        double gamma = 0.5d * dampingTerm;
        double newDisplacement;
        if (damping >= 0.0d && damping < 1.0d && omegaD > EPSILON) {
            double decay = Math.exp(-gamma * dt);
            double c2 = (velocity + (gamma * displacement)) / omegaD;
            double angle = omegaD * dt;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            newDisplacement = ((displacement * cos) + (c2 * sin)) * decay;
            animData.velocity = (-gamma * newDisplacement) + (((c2 * cos) - (displacement * sin)) * omegaD * decay);
        } else if (damping > 1.0d && omegaD > EPSILON) {
            // Pure decaying exponential form: A*exp(r1*dt) + B*exp(r2*dt) with r1, r2 < 0.
            // Mathematically identical to (x0*cosh + c2*sinh)*exp(-gamma*dt) without Infinity*0=NaN overflow.
            double c2 = (velocity + (gamma * displacement)) / omegaD;
            double a = 0.5d * (displacement + c2);
            double b = 0.5d * (displacement - c2);
            double r1 = -gamma + omegaD;
            double r2 = -gamma - omegaD;
            double e1 = Math.exp(r1 * dt);
            double e2 = Math.exp(r2 * dt);
            newDisplacement = (a * e1) + (b * e2);
            animData.velocity = (a * r1 * e1) + (b * r2 * e2);
        } else {
            // Critically damped (damping == 1.0) or degenerate omegaD -> 0 fallback
            double decay = Math.exp(-gamma * dt);
            double c2 = velocity + (gamma * displacement);
            newDisplacement = (displacement + (c2 * dt)) * decay;
            animData.velocity = (-gamma * newDisplacement) + (c2 * decay);
        }
        if (isProgress) {
            animData.progress = newDisplacement + target;
        } else {
            animData.value = newDisplacement + target;
        }
    }

    @Override
    @Deprecated
    public double updateVelocity(double velocity, double p1, double p2, double deltaT, double... factors) {
        return (velocity * (1.0d - (Math.max(p2, 60.0d) * deltaT))) + ((float) (p1 * (factors[0] - factors[1]) * deltaT));
    }
}

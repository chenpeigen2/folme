package org.miui.animation.physics;

import org.miui.animation.internal.AnimData;

/* loaded from: C:\Users\peigen1.chen\.gemini\antigravity-cli\brain\10a6833f-7b0e-4b3c-b709-a2ee2ef15592\scratch\dex\classes2.dex */
public class SpringOperator implements PhysicsOperator {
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

    @Override // org.miui.animation.physics.PhysicsOperator
    public void getParameters(double[] factors, double[] params) {
        double d = factors[0];
        double d2 = 6.283185307179586d / factors[1];
        double d3 = factors.length >= 3 ? factors[2] : 1.0d;
        params[0] = Math.pow(d2, 2.0d) * d3;
        params[1] = 2.0d * d2 * d * d3;
        if (params.length >= 3) {
            if (d > 1.0d) {
                params[2] = d2 * Math.sqrt((d * d) - 1.0d);
            } else {
                if (d < 0.0d || d >= 1.0d) {
                    return;
                }
                params[2] = d2 * Math.sqrt(1.0d - (d * d));
            }
        }
    }

    public static void updateValues(AnimData animData, double damping, double dampingTerm, double omegaD, double dt, boolean isProgress) {
        double target = isProgress ? 1.0d : animData.targetValue;
        double current = isProgress ? animData.progress : animData.value;
        double velocity = animData.velocity;
        double displacement = current - target;
        double decay = Math.exp(-0.5d * dampingTerm * dt);
        double newDisplacement = 0.0d;
        if (damping >= 0.0d && damping < 1.0d) {
            double c2 = (velocity + (0.5d * dampingTerm * displacement)) / omegaD;
            double angle = omegaD * dt;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            newDisplacement = ((displacement * cos) + (c2 * sin)) * decay;
            animData.velocity = (-0.5d * newDisplacement * dampingTerm) + (((c2 * cos) - (displacement * sin)) * omegaD * decay);
        } else if (damping == 1.0d) {
            double c2 = velocity + (0.5d * dampingTerm * displacement);
            newDisplacement = (displacement + (c2 * dt)) * decay;
            animData.velocity = (-0.5d * newDisplacement * dampingTerm) + (c2 * decay);
        } else if (damping > 1.0d) {
            double c2 = (velocity + (0.5d * dampingTerm * displacement)) / omegaD;
            double angle = omegaD * dt;
            double cosh = Math.cosh(angle);
            double sinh = Math.sinh(angle);
            newDisplacement = ((displacement * cosh) + (c2 * sinh)) * decay;
            animData.velocity = (-0.5d * newDisplacement * dampingTerm) + (((c2 * cosh) + (displacement * sinh)) * omegaD * decay);
        }
        if (isProgress) {
            animData.progress = newDisplacement + target;
        } else {
            animData.value = newDisplacement + target;
        }
    }

    @Override // org.miui.animation.physics.PhysicsOperator
    @Deprecated
    public double updateVelocity(double velocity, double p1, double p2, double deltaT, double... factors) {
        return (velocity * (1.0d - (Math.max(p2, 60.0d) * deltaT))) + ((float) (p1 * (factors[0] - factors[1]) * deltaT));
    }
}

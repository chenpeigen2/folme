package org.miui.animation.physics;

import org.miui.animation.internal.AnimData;

/* loaded from: C:\Users\peigen1.chen\.gemini\antigravity-cli\brain\10a6833f-7b0e-4b3c-b709-a2ee2ef15592\scratch\dex\classes2.dex */
public class SpringOperator implements PhysicsOperator {
    double[] params;

    @Deprecated
    public double updateVelocity(double d, float f, float... fArr) {
        if (this.params == null) {
            return d;
        }
        double[] dArr = new double[fArr.length];
        for (int i = 0; i < fArr.length; i++) {
            dArr[i] = fArr[i];
        }
        double[] dArr2 = this.params;
        return updateVelocity(d, dArr2[0], dArr2[1], f, dArr);
    }

    @Override // org.miui.animation.physics.PhysicsOperator
    public void getParameters(double[] dArr, double[] dArr2) {
        double d = dArr[0];
        double d2 = 6.283185307179586d / dArr[1];
        double d3 = dArr.length >= 3 ? dArr[2] : 1.0d;
        dArr2[0] = Math.pow(d2, 2.0d) * d3;
        dArr2[1] = 2.0d * d2 * d * d3;
        if (dArr2.length >= 3) {
            if (d > 1.0d) {
                dArr2[2] = d2 * Math.sqrt((d * d) - 1.0d);
            } else {
                if (d < 0.0d || d >= 1.0d) {
                    return;
                }
                dArr2[2] = d2 * Math.sqrt(1.0d - (d * d));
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
    public double updateVelocity(double d, double d2, double d3, double d4, double... dArr) {
        return (d * (1.0d - (Math.max(d3, 60.0d) * d4))) + ((float) (d2 * (dArr[0] - dArr[1]) * d4));
    }
}

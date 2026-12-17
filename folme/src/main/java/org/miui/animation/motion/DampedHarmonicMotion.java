package org.miui.animation.motion;

import org.miui.animation.function.CriticalDamping;
import org.miui.animation.function.Differentiable;
import org.miui.animation.function.OverDamping;
import org.miui.animation.function.UnderDamping;

/**
 * This class describes a damped harmonic motion.
 */
public class DampedHarmonicMotion extends BaseMotion implements Motion {
    private final double p;
    private final double q;
    private final double g;
    private final double xStar;

    private Differentiable function;

    /**
     * Create a damped harmonic motion, with the given params.
     * Note that if you want a gravity effect, the acceleration would most likely be negative,
     * since the gravity has an opposite direction against the common axis.
     *
     * @param zeta the damping ratio.
     * @param omega the natural angular frequency.
     * @param base the stop point of the motion.
     * @param acceleration the environment acceleration, like gravity.
     */
    public DampedHarmonicMotion(double zeta, double omega, double base, double acceleration) {
        if (zeta == 0) {
            throw new IllegalArgumentException("zeta must not be 0");
        }
        if (omega == 0) {
            throw new IllegalArgumentException("omega must not be 0");
        }
        p = 2 * zeta * omega;
        q = omega * omega;
        g = acceleration;
        xStar = -g / q + base;
        function = null;
    }

    @Override
    protected void onInitialXChanged() {
        super.onInitialXChanged();
        function = null;
    }

    @Override
    protected void onInitialVChanged() {
        super.onInitialVChanged();
        function = null;
    }

    @Override
    public Differentiable solve() {
        if (function == null) {
            solveInternal();
        }
        return function;
    }

    private void solveInternal() {
        double delta = p * p - 4 * q;
        double deltaX = getInitialX() - xStar;
        if (delta > 0) {
            double deltaRoot = Math.sqrt(delta);
            double r1 = (deltaRoot - p) / 2;
            double r2 = (-deltaRoot - p) / 2;
            double c1 = (getInitialV() - deltaX * r2) / deltaRoot;
            double c2 = -(getInitialV() - deltaX * r1) / deltaRoot;
            function = new OverDamping(c1, c2, r1, r2, xStar);
        } else if (delta == 0) {
            double r = -p / 2;
            double c1 = deltaX;
            double c2 = getInitialV() - deltaX * r;
            function = new CriticalDamping(c1, c2, r, xStar);
        } else {
            double alpha = -p / 2;
            double beta = Math.sqrt(-delta) / 2;
            double c1 = deltaX;
            double c2 = (getInitialV() - deltaX * alpha) / beta;
            function = new UnderDamping(c1, c2, alpha, beta, xStar);
        }
    }

    @Override
    public double stopPosition() {
        return xStar + g / p;
    }

    @Override
    public double stopSpeed() {
        return 0;
    }

    @Override
    public double finishTime() {
        if (getInitialX() == stopPosition() && getInitialV() == stopSpeed()) {
            return 0;
        }
        return super.finishTime();
    }
}

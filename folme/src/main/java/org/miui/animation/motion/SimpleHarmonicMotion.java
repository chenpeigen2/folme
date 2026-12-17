package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.Trigonometric;

/**
 * This class describes a simple harmonic motion.
 */
public class SimpleHarmonicMotion extends BaseMotion implements Motion {
    private double omega;

    private double xStar;

    private Differentiable function;

    /**
     * Setup the motion params in physical form.
     * @param k stiffness coefficient.
     * @param g gravity.
     * @param m mass.
     */
    public SimpleHarmonicMotion(double k, double g, double m) {
        omega = Math.sqrt(k / m);
        xStar = m * g / k;
        function = null;
    }

    /**
     * Setup the motion params in equation form.
     * @param omega the natural angular frequency.
     */
    public SimpleHarmonicMotion(double omega) {
        this.omega = omega;
        xStar = 0;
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
            double deltaX = getInitialX() - xStar;
            double a = Math.sqrt(deltaX * deltaX + getInitialV() * getInitialV() / omega / omega);
            double phi = Math.atan2(-getInitialV(), omega * deltaX);
            function = new Trigonometric(a, omega, phi, xStar);
        }
        return function;
    }

    @Override
    public double finishTime() {
        if (getInitialX() == stopPosition() && getInitialV() == stopSpeed()) {
            return 0;
        }
        return super.finishTime();
    }
}

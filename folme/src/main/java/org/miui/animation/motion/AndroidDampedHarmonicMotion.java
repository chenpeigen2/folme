package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.Function;

public class AndroidDampedHarmonicMotion extends DampedHarmonicMotion implements AndroidMotion {
    private final double p;
    private final double q;
    private final double xStar;
    private final double g;

    private double threshold;
    private double finishTime;

    public AndroidDampedHarmonicMotion(double zeta, double omega, double base, double acceleration) {
        super(zeta, omega, base, acceleration);
        p = 2 * zeta * omega;
        q = omega * omega;
        xStar = -acceleration / q + base;
        g = acceleration;
    }

    @Override
    public void setThreshold(double threshold) {
        this.threshold = threshold;
        finishTime = Double.NaN;
    }

    @Override
    protected void onInitialXChanged() {
        super.onInitialXChanged();
        finishTime = Double.NaN;
    }

    @Override
    protected void onInitialVChanged() {
        super.onInitialVChanged();
        finishTime = Double.NaN;
    }

    /**
     * Get the stop time of the damping.
     * We use energy conservation law to calculate the stop time.
     * We assume that the damping is stopped when the energy is attenuated to {threshold} times
     * of the initial energy.
     * @return the stop time, from 0.
     */
    @Override
    public double finishTime() {
        if (Double.isNaN(finishTime)) {
            finishTime = solveFinishTime();
        }
        return finishTime;
    }

    private double solveFinishTime() {
        double superFinishTime = super.finishTime();
        if (superFinishTime == 0 || threshold == 0) {
            return superFinishTime;
        }
        Differentiable function = solve();
        if (g == 0) {
            // When no extra force is considered, We can use Et = E0 * exp(-2ζω0t)
            // to solve the stop time.
            return -Math.log(threshold) / p;
        }
        // According to energy conservation law, E = 1/2kx^2 + 1/2mv^2 - mgh.
        // So, the function takes e = 2E/m = qx^2 + v^2 - 2gh.
        final Function f = t -> {
            double x = function.apply(t);
            double v = function.derivative().apply(t);
            return q * x * x + v * v - 2 * g * (x - xStar);
        };
        double e0 = f.apply(0);
        double eStop = q * xStar * xStar;
        double eTh = (e0 - eStop) * threshold;
        // The following code is a bisection method to solve the stop time.
        // First, find the range of stop time.
        double tl = 0;
        double tr = 1;
        double e = f.apply(tr);
        while (e > eStop + eTh) {
            tl = tr;
            tr = tr + 1;
            e = f.apply(tr);
        }
        // Then, use bisection to solve the approximate time when the e comes to
        // [eStop - eTh, eStop + eTh].
        while (true) {
            double tm = (tl + tr) / 2;
            double em = f.apply(tm);
            if (em > eStop + eTh) {
                tl = tm;
            } else if (em < eStop - eTh) {
                tr = tm;
            } else {
                // we prefer the less result
                tr = tm;
            }
            if (tr - tl < threshold) {
                return tr;
            }
        }
    }
}

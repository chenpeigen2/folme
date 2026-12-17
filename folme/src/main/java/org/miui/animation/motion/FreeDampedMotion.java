package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.FreeDamping;

/**
 * This class describes a free damped motion.
 */
public class FreeDampedMotion extends BaseMotion implements Motion {
    private final double p;
    private final double g;

    private Differentiable function;

    /**
     * Setup the motion params in physical form.
     * @param p damping-mass coefficient.
     * @param g gravity.
     */
    public FreeDampedMotion(double p, double g) {
        this.g = g;
        this.p = p;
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
            double c = getInitialV() - g / p;
            double d = getInitialX() + c / p;
            function = new FreeDamping(c, d, p, g);
        }
        return function;
    }

    @Override
    public double finishTime() {
        if (g == 0 && getInitialV() == 0) {
            return 0;
        }
        return super.finishTime();
    }

    @Override
    public double stopPosition() {
        if (g == 0) {
            return getInitialX() + getInitialV() / p;
        }
        return Double.POSITIVE_INFINITY;
    }

    @Override
    public double stopSpeed() {
        return g / p;
    }
}

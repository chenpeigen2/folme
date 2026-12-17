package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.Parabolic;

/**
 * This class describes a uniformly accelerated/decelerated motion.
 */
public class UniformlyAcceleratedMotion extends BaseMotion implements Motion {
    private final double a;

    private Differentiable function;

    /**
     * Setup the motion params in physical form.
     * @param a acceleration. Can be negative.
     */
    public UniformlyAcceleratedMotion(double a) {
        this.a = a;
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
            function = new Parabolic(a / 2, getInitialV(), getInitialX());
        }
        return function;
    }
}

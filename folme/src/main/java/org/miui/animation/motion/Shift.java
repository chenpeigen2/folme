package org.miui.animation.motion;

import org.miui.animation.function.Constant;
import org.miui.animation.function.Differentiable;

public final class Shift extends InstantMotion implements Motion {
    private final double v;
    private Differentiable function;

    public Shift(double v) {
        this.v = v;
    }

    @Override
    public Differentiable solve() {
        if (function == null) {
            function = new Constant(getInitialX());
        }
        return function;
    }

    @Override
    public double stopPosition() {
        return getInitialX();
    }

    @Override
    public double stopSpeed() {
        return v;
    }
}

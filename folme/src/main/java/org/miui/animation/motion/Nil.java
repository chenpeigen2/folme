package org.miui.animation.motion;

import org.miui.animation.function.Constant;
import org.miui.animation.function.Differentiable;

public final class Nil extends InstantMotion {
    private Differentiable function;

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
        return getInitialV();
    }
}

package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;

public final class FunctionMotion extends BaseMotion implements Motion {
    private final Differentiable function;

    public FunctionMotion(Differentiable function) {
        this.function = function;
    }

    @Override
    public Differentiable solve() {
        return function;
    }
}

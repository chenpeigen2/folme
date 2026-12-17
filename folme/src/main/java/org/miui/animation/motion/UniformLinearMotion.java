package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.Linear;

public class UniformLinearMotion extends BaseMotion implements Motion {
    private Differentiable function;

    public UniformLinearMotion() {
        // empty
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
            function = new Linear(getInitialV(), getInitialX());
        }
        return function;
    }
}

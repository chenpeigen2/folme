package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.Polynomial;

public final class PolynomialMotion extends BaseMotion implements Motion {
    private final Differentiable function;

    public PolynomialMotion(int n, double... a) {
        function = new Polynomial(n, a);
    }

    public PolynomialMotion(Polynomial polynomial) {
        function = polynomial;
    }

    @Override
    public Differentiable solve() {
        return function;
    }
}

package org.miui.animation.function;

public interface Damping extends Differentiable {
    @Override
    double apply(double x);

    @Override
    Function derivative();
}

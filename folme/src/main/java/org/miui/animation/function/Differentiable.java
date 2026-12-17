package org.miui.animation.function;

/**
 * A differentiable function has a derivative that describes the tension of
 * the original function.
 */
public interface Differentiable extends Function {
    @Override
    double apply(double x);

    Function derivative();
}

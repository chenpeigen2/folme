package org.miui.animation.function;

public class DifferentiableImpl implements Differentiable {
    private final Function function;
    private final Function derivative;

    public DifferentiableImpl(Function primitive, Function derivative) {
        this.function = primitive;
        this.derivative = derivative;
    }

    @Override
    public double apply(double x) {
        return function.apply(x);
    }

    @Override
    public Function derivative() {
        return derivative;
    }
}

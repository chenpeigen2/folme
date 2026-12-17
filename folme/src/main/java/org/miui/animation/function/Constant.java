package org.miui.animation.function;

public class Constant implements Differentiable {
    public static final Constant ZERO = new Constant(0);

    private final double c;

    public Constant(double c) {
        this.c = c;
    }

    @Override
    public double apply(double t) {
        return c;
    }

    @Override
    public Function derivative() {
        return ZERO;
    }
}

package org.miui.animation.function;

public class InverseProportional implements Differentiable {
    private final double k;
    private Function derivative;

    public InverseProportional(double k) {
        this.k = k;
    }

    @Override
    public double apply(double t) {
        return k / t;
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = t -> -k / t / t;
        }
        return derivative;
    }
}

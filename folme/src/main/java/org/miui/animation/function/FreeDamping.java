package org.miui.animation.function;

public class FreeDamping implements Differentiable {
    private final double c;
    private final double d;
    private final double p;
    private final double g;
    private Function derivative;

    public FreeDamping(double c, double d, double p, double g) {
        this.c = c;
        this.d = d;
        this.p = p;
        this.g = g;
    }

    @Override
    public double apply(double t) {
        return -(c / p) * Math.exp(-p * t) + (g / p) * t + d;
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = t -> c * Math.exp(-p * t) + g / p;
        }
        return derivative;
    }
}

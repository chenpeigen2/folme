package org.miui.animation.function;

public class Exponential implements Differentiable {
    public static final Exponential EXP = new Exponential();

    private final double k;
    private final double a;
    private final boolean isExp;
    private Function derivative;

    private Exponential() {
        this(1, Math.E);
        derivative = this;
    }

    public Exponential(double a) {
        this(1, a);
    }

    public Exponential(double k, double a) {
        this.k = k;
        this.a = a;
        isExp = a == Math.E;
    }

    @Override
    public double apply(double t) {
        return k * (isExp ? Math.pow(a, t) : Math.exp(t));
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = isExp ? new Exponential(k, Math.E) : new Exponential(k * Math.log(a), a);
        }
        return derivative;
    }
}

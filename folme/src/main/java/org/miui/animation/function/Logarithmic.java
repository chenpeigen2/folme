package org.miui.animation.function;

public class Logarithmic implements Differentiable {
    private final double k;
    private final double a;
    private final boolean isLn;
    private Function derivative;

    public Logarithmic(double a) {
        this(1, a);
    }

    public Logarithmic(double k, double a) {
        this.k = k;
        this.a = a;
        isLn = a == Math.E;
    }

    @Override
    public double apply(double t) {
        return isLn ? k * Math.log(t) : k * Math.log(t) / Math.log(a);
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = new InverseProportional(isLn ? k : k / Math.log(a));
        }
        return derivative;
    }
}

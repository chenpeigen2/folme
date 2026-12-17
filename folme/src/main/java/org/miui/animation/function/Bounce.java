package org.miui.animation.function;

public class Bounce implements Differentiable{

    private static double bounce(double t) {
        return t * t * 8.0;
    }

    @Override
    public double apply(double t) {
        t *= 1.1226;
        if (t < 0.3535) return bounce(t);
        else if (t < 0.7408) return bounce(t - 0.54719) + 0.7;
        else if (t < 0.9644) return bounce(t - 0.8526) + 0.9;
        else return bounce(t - 1.0435) + 0.95;
    }

    @Override
    public Function derivative() {
        return Constant.ZERO;
    }
}

package org.miui.animation.function;

import java.util.Locale;

public class UnderDamping implements Damping {
    private final double c1;
    private final double c2;
    private final double alpha;
    private final double beta;
    private final double xStar;
    private Function derivative;

    public UnderDamping(double c1, double c2, double alpha, double beta, double xStar) {
        this.c1 = c1;
        this.c2 = c2;
        this.alpha = alpha;
        this.beta = beta;
        this.xStar = xStar;
    }

    @Override
    public double apply(double t) {
        return Math.exp(alpha * t) * (c1 * Math.cos(beta * t) + c2 * Math.sin(beta * t)) + xStar;
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = t ->
                    Math.exp(alpha * t) * (
                            (c1 * alpha + c2 * beta) * Math.cos(beta * t)
                          + (c2 * alpha - c1 * beta) * Math.sin(beta * t)
                    );
        }
        return derivative;
    }

    @Override
    public String toString() {
        return String.format(Locale.getDefault(), "UnderDamping{c1=%.3f c2=%.3f a=%.3f b=%.3f x*=%.3f}",
                c1, c2, alpha, beta, xStar);
    }
}

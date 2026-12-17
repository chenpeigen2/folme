package org.miui.animation.function;

import java.util.Locale;

public class OverDamping implements Damping {
    private final double c1;
    private final double c2;
    private final double r1;
    private final double r2;
    private final double xStar;
    private Function derivative;

    public OverDamping(double c1, double c2, double r1, double r2, double xStar) {
        this.c1 = c1;
        this.c2 = c2;
        this.r1 = r1;
        this.r2 = r2;
        this.xStar = xStar;
    }

    @Override
    public double apply(double t) {
        return c1 * Math.exp(r1 * t) + c2 * Math.exp(r2 * t) + xStar;
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = t -> c1 * r1 * Math.exp(r1 * t) + c2 * r2 * Math.exp(r2 * t);
        }
        return derivative;
    }

    @Override
    public String toString() {
        return String.format(Locale.getDefault(), "OverDamping{c1=%.3f c2=%.3f r1=%.3f r2=%.3f, x*=%.3f}",
                c1, c2, r1, r2, xStar);
    }
}

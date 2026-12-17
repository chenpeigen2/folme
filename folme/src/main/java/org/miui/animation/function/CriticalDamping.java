package org.miui.animation.function;

import java.util.Locale;

public class CriticalDamping implements Damping {
    private final double c1;
    private final double c2;
    private final double r;
    private final double xStar;
    private Function derivative;

    public CriticalDamping(double c1, double c2, double r, double xStar) {
        this.c1 = c1;
        this.c2 = c2;
        this.r = r;
        this.xStar = xStar;
    }

    @Override
    public double apply(double t) {
        return (c1 + c2 * t) * Math.exp(r * t) + xStar;
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = t -> (c1 * r + c2 * (r * t + 1)) * Math.exp(r * t);
        }
        return derivative;
    }

    @Override
    public String toString() {
        return String.format(Locale.getDefault(), "CriticalDamping{c1=%.3f c2=%.3f r=%.3f x*=%.3f}",
                c1, c2, r, xStar);
    }
}

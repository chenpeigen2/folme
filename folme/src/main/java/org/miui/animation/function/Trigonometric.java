package org.miui.animation.function;

public class Trigonometric implements Differentiable {
    private final double a;
    private final double omega;
    private final double phi;
    private final double xStar;
    private Function derivative;

    public Trigonometric(double a, double omega, double phi, double xStar) {
        this.a = a;
        this.omega = omega;
        this.phi = phi;
        this.xStar = xStar;
    }

    @Override
    public double apply(double t) {
        return a * Math.cos(omega * t + phi) + xStar;
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = new Trigonometric(omega * a, omega, phi + Math.PI / 2, 0);
        }
        return derivative;
    }
}

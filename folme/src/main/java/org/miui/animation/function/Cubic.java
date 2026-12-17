package org.miui.animation.function;

public class Cubic extends Polynomial implements Differentiable {
    public Cubic(double a, double b, double c, double d) {
        super(3, a, b, c, d);
    }
}

package org.miui.animation.function;

public class Linear extends Polynomial implements Differentiable {
    public Linear(double k, double b) {
        super(1, k, b);
    }
}

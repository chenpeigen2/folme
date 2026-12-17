package org.miui.animation.function;

public class AccelerateDecelerate implements Differentiable {
    public AccelerateDecelerate(){
    }

    @Override
    public double apply(double t) {
        return (float)(Math.cos((t + 1) * Math.PI) / 2.0f) + 0.5f;
    }

    @Override
    public Function derivative() {
        return Constant.ZERO;
    }
}

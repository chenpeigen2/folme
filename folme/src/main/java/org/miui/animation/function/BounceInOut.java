package org.miui.animation.function;

public class BounceInOut implements Differentiable{

    @Override
    public double apply(double t) {
        if (t < 0.5f) {
            return new BounceIn().apply(t * 2) * 0.5f;
        } else {
            return new BounceOut().apply(t * 2 - 1) * 0.5f + 0.5f;
        }
    }

    @Override
    public Function derivative() {
        return Constant.ZERO;
    }
}

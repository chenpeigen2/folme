package org.miui.animation.function;

public class BounceIn implements Differentiable{

    @Override
    public double apply(double t) {
        return 1.0 - new BounceOut().apply(1.0 - t);
    }

    @Override
    public Function derivative() {
        return Constant.ZERO;
    }
}

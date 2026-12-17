package org.miui.animation.function;

public class BounceOut implements Differentiable{

    @Override
    public double apply(double t) {
        if (t < (1 / 2.75)) {
            return 7.5625f * t * t;
        } else if (t < (2 / 2.75)) {
            t -= (1.5 / 2.75);
            return 7.5625f * t * t + 0.75f;
        } else if (t < (2.5 / 2.75)) {
            t -= (2.25 / 2.75);
            return 7.5625f * t * t + 0.9375f;
        } else {
            t -= (2.625 / 2.75);
            return 7.5625f * t * t + 0.984375f;
        }
    }

    @Override
    public Function derivative() {
        return Constant.ZERO;
    }
}

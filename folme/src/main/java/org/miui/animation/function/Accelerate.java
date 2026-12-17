package org.miui.animation.function;

public class Accelerate implements Differentiable {
    private final double mFactor;
    private final double mDoubleFactor;
    public Accelerate(){
        mFactor = 1.0;
        mDoubleFactor = 2.0;
    }

    public Accelerate(double factor){
        mFactor = factor;
        mDoubleFactor = 2 * factor;
    }

    @Override
    public double apply(double t) {
        if (mFactor == 1.0f) {
            return t * t;
        } else {
            return Math.pow(t, mDoubleFactor);
        }
    }

    @Override
    public Function derivative() {
        return Constant.ZERO;
    }
}

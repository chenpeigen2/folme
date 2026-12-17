package org.miui.animation.function;

public class Decelerate implements Differentiable {
    private double mFactor = 1.0;
    public Decelerate(){
        mFactor = 1.0;
    }

    public Decelerate(double factor){
        mFactor = factor;
    }

    @Override
    public double apply(double t) {
        float result;
        if (mFactor == 1.0) {
            result = (float)(1.0 - (1.0 - t) * (1.0 - t));
        } else {
            result = (float)(1.0f - Math.pow((1.0f - t), 2 * mFactor));
        }
        return result;
    }

    @Override
    public Function derivative() {
        return Constant.ZERO;
    }
}

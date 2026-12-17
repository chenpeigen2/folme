package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.Function;

public final class MotionConverter implements Motion {
    private final Motion mMotion;
    private final double mZeroPoint;
    private final double mScale;
    private Differentiable function;

    public MotionConverter(Motion motion, double zeroPoint, double scale) {
        if (scale == 0) {
            throw new IllegalArgumentException("scale must not be zero");
        }
        mMotion = motion;
        mZeroPoint = zeroPoint;
        mScale = scale;
    }

    @Override
    public void setInitialX(double initialX) {
        mMotion.setInitialX((initialX - mZeroPoint) / mScale);
    }

    @Override
    public void setInitialV(double initialV) {
        mMotion.setInitialV(initialV / mScale);
    }

    @Override
    public double getInitialX() {
        return mScale + mZeroPoint;
    }

    @Override
    public double getInitialV() {
        return mMotion.getInitialV() * mScale;
    }

    @Override
    public Differentiable solve() {
        if (function == null) {
            function = new Differentiable() {
                @Override
                public double apply(double x) {
                    return mMotion.solve().apply(x) * mScale + mZeroPoint;
                }

                @Override
                public Function derivative() {
                    return x -> mMotion.solve().derivative().apply(x) * mScale;
                }
            };
        }
        return function;
    }

    @Override
    public double finishTime() {
        return mMotion.finishTime();
    }

    @Override
    public double stopPosition() {
        return mMotion.stopPosition() * mScale + mZeroPoint;
    }

    @Override
    public double stopSpeed() {
        return mMotion.stopSpeed() * mScale;
    }
}

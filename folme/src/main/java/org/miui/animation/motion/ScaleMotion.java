package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.DifferentiableScale;

public class ScaleMotion extends BaseMotion {
    private final Motion base;
    private final double scaleX;
    private final double scaleTime;
    private final double pivotX;
    private Differentiable function;

    public ScaleMotion(Motion base, double scaleX) {
        this(base, scaleX, 1);
    }

    public ScaleMotion(Motion base, double scaleX, double scaleTime) {
        this(base, scaleX, scaleTime, 0);
    }

    public ScaleMotion(Motion base, double scaleX, double scaleTime, double pivotX) {
        this.base = base;
        this.scaleX = scaleX;
        this.scaleTime = scaleTime;
        this.pivotX = pivotX;
    }

    @Override
    public Differentiable solve() {
        if (function == null) {
            Differentiable baseFunc = base.solve();
            if (baseFunc != null) {
                function = new DifferentiableScale(baseFunc, scaleTime, scaleX, 0, pivotX);
            }
        }
        return function;
    }

    @Override
    public double finishTime() {
        return base.finishTime() * scaleTime;
    }

    @Override
    public double stopPosition() {
        return (base.stopPosition() - pivotX) * scaleX + pivotX;
    }

    @Override
    public double stopSpeed() {
        return base.stopSpeed() * scaleX / scaleTime;
    }
}

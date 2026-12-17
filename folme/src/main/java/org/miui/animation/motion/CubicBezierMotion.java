package org.miui.animation.motion;

import org.miui.animation.function.Bezier;
import org.miui.animation.function.Differentiable;

public class CubicBezierMotion extends BaseMotion {
    private final double x1;
    private final double y1;
    private final double x2;
    private final double y2;

    public CubicBezierMotion(double x1, double y1, double x2, double y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    @Override
    public Differentiable solve() {
        return new Bezier(0, 0, x1, y1, x2, y2, 1, 1);
    }

    @Override
    public double finishTime() {
        return 1;
    }

    @Override
    public double stopPosition() {
        return 1;
    }

    @Override
    public double stopSpeed() {
        return 0;
    }
}

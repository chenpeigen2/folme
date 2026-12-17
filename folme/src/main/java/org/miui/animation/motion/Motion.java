package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;

public interface Motion {
    void setInitialX(double initialX);

    void setInitialV(double initialV);

    double getInitialX();

    double getInitialV();

    Differentiable solve();

    default double finishTime() {
        return Double.POSITIVE_INFINITY;
    }

    default double stopPosition() {
        return Double.NaN;
    }

    default double stopSpeed() {
        return Double.NaN;
    }
}

package org.miui.animation.motion;

import org.miui.animation.function.Constant;
import org.miui.animation.function.Differentiable;

public final class Teleport extends InstantMotion implements Motion {
    public static final int MODE_ABSOLUTE = 0;
    public static final int MODE_RELATIVE = 1;

    private final int mode;
    private final double x;
    private Differentiable function;

    public Teleport(double x) {
        this(MODE_ABSOLUTE, x);
    }

    public Teleport(int mode, double x) {
        this.mode = mode;
        this.x = x;
        if (mode == MODE_ABSOLUTE) {
            function = new Constant(x);
        }
    }

    @Override
    protected void onInitialXChanged() {
        super.onInitialXChanged();
        if (mode == MODE_RELATIVE) {
            function = null;
        }
    }

    @Override
    public Differentiable solve() {
        if (function == null) {
            function = new Constant(getInitialX() + x);
        }
        return function;
    }

    @Override
    public double stopPosition() {
        switch (mode) {
            case MODE_ABSOLUTE:
                return x;
            case MODE_RELATIVE:
                return getInitialX() + x;
            default:
                return super.stopPosition();
        }
    }

    @Override
    public double stopSpeed() {
        return getInitialV();
    }
}

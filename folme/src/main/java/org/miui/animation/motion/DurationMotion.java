package org.miui.animation.motion;

import org.miui.animation.function.Differentiable;

/**
 * This wraps an origin motion with a duration limit.
 * The motion will be terminated after the duration time.
 */
public final class DurationMotion implements Motion {
    public static final double DURATION_FOREVER = Double.POSITIVE_INFINITY;

    private final Motion origin;
    private final double duration;
    private final boolean stopAtEnd;

    public DurationMotion(Motion origin, double duration) {
        this(origin, duration, true);
    }

    public DurationMotion(Motion origin, double duration, boolean stopAtEnd) {
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
        }
        this.origin = origin;
        this.duration = duration;
        this.stopAtEnd = stopAtEnd;
    }

    @Override
    public void setInitialX(double initialX) {
        origin.setInitialX(initialX);
    }

    @Override
    public void setInitialV(double initialV) {
        origin.setInitialV(initialV);
    }

    @Override
    public double getInitialX() {
        return origin.getInitialX();
    }

    @Override
    public double getInitialV() {
        return origin.getInitialV();
    }

    @Override
    public Differentiable solve() {
        return origin.solve();
    }

    @Override
    public double finishTime() {
        return duration;
    }

    @Override
    public double stopPosition() {
        double originFinishTime = origin.finishTime();
        return originFinishTime < duration ? origin.stopPosition() : origin.solve().apply(duration);
    }

    @Override
    public double stopSpeed() {
        if (stopAtEnd) {
            return 0;
        }
        double originFinishTime = origin.finishTime();
        return originFinishTime < duration ? origin.stopSpeed() : origin.solve().derivative().apply(duration);
    }
}

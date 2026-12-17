package org.miui.animation.easing;

import org.miui.animation.motion.CubicBezierMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.ScaleMotion;

/**
 * Cubic Bézier curve that uses the following 3 lines:
 * <p>(0, 0) - (x1, y1)</p>
 * <p>(x1, y1) - (x2, y2)</p>
 * <p>(x2, y2) - (1, 1)</p>
 * And you should ensure that 0 &le; x1, x2 &le; 1.
 */
public class CubicBezierEasing implements SimpleEasing {
    private final double x1;
    private final double y1;
    private final double x2;
    private final double y2;
    private final double duration;

    public CubicBezierEasing(double duration, double x1, double y1, double x2, double y2) {
        if (x1 < 0 || x1 > 1) {
            throw new IllegalArgumentException("x1 must be between [0, 1]");
        }
        if (x2 < 0 || x2 > 1) {
            throw new IllegalArgumentException("x2 must be between [0, 1]");
        }
        this.duration = duration;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    @Override
    public Motion newMotion() {
        return new ScaleMotion(new CubicBezierMotion(x1, y1, x2, y2), 1, duration);
    }

    @Override
    public double duration() {
        return duration;
    }

    @Override
    public double startSpeed() {
        return 0;
    }
}

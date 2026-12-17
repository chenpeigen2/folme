package org.miui.animation.function;

public class Bezier implements Differentiable {
    private static final Bezier ZERO = new Bezier(null, null, null);

    private final double[] originX;
    private final double[] x;
    private final double[] y;
    private double[] p;
    private Differentiable derivative;

    public Bezier(double... params) {
        originX = x = new double[params.length / 2];
        y = new double[params.length / 2];
        for (int i = 0; i < x.length; i++) {
            x[i] = params[i * 2];
            y[i] = params[i * 2 + 1];
        }
    }

    private Bezier(double[] originX, double[] x, double[] y) {
        this.originX = originX;
        this.x = x;
        this.y = y;
    }

    @Override
    public double apply(double x) {
        if (this == ZERO) {
            return 0;
        }
        double t = getTForXValue(x);
        if (originX == this.x) {
            return solveAxis(y, t);
        } else {
            double res = solveAxis(y, t) / solveAxis(this.x, t);
            if (Double.isNaN(res)) {
                return 0;
            }
            return Math.min(1e6, Math.max(res, -1e6));
        }
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            derivative = solveDerivative();
        }
        return derivative;
    }

    private Bezier solveDerivative() {
        if (this == ZERO) {
            return ZERO;
        }
        int order = y.length - 1;
        if (order <= 1) {
            return ZERO;
        }
        double[] newX = new double[order];
        double[] newY = new double[order];
        for (int i = 0; i < order; i++) {
            newX[i] = order * (x[i + 1] - x[i]);
            newY[i] = order * (y[i + 1] - y[i]);
        }
        return new Bezier(x, newX, newY);
    }

    private double solveAxis(final double[] axis, final double t) {
        // Special case start and end.
        if (t == 0.0d) {
            return axis[0];
        }
        if (t == 1.0d) {
            return axis[axis.length - 1];
        }
        if (p == null || p.length < axis.length) {
            p = new double[axis.length];
        }
        System.arraycopy(axis, 0, p, 0, axis.length);
        for (int i = axis.length - 1; i > 0; i--) {
            for (int j = 0; j < i; j++) {
                p[j] = linearInterpolate(p[j], p[j + 1], t);
            }
        }
        return p[0];
    }

    private double linearInterpolate(double a, double b, double progress) {
        return a + (b - a) * progress;
    }

    private double getTForXValue(final double x) {
        final double epsilon = 1e-6d;
        final int iterations = 8;
        // Try gradient descent to solve for t. If it works, it is very fast.
        double t = x;
        double minT = 0.0d;
        double maxT = 1.0d;
        double value = 0.0d;
        for (int i = 0; i < iterations; i++) {
            value = solveAxis(originX, t);
            double derivative = (solveAxis(originX, t + epsilon) - value) / epsilon;
            if (Math.abs(value - x) < epsilon) {
                return t;
            } else if (Math.abs(derivative) < epsilon) {
                break;
            } else {
                if (value < x) {
                    minT = t;
                } else {
                    maxT = t;
                }
                t -= (value - x) / derivative;
            }
        }
        // If the gradient descent got stuck in a local minimum, e.g. because the
        // derivative was close to 0, use an interval bisection instead.
        for (int i = 0; Math.abs(value - x) > epsilon && i < iterations; i++) {
            if (value < x) {
                minT = t;
                t = (t + maxT) / 2.0d;
            } else {
                maxT = t;
                t = (t + minT) / 2.0d;
            }
            value = solveAxis(originX, t);
        }
        return t;
    }
}

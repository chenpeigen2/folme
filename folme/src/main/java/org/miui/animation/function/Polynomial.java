package org.miui.animation.function;

/**
 * This class describes a n-th order polynomial.
 * We calculate with 秦九韶算法 (aka Horner's scheme).
 */
public class Polynomial implements Differentiable {
    private final double[] a;
    private Function derivative;

    public Polynomial(int n, double... a) {
        if (a.length != n + 1) {
            throw new IllegalArgumentException("params must have a length of " + (n + 1));
        }
        if (a[0] != 0) {
            this.a = a;
        } else {
            // we allow leading zeros because this makes the solving of derivative easier.
            int i;
            for (i = 1; i < a.length; i++) {
                if (a[i] != 0) break;
            }
            if (i == a.length) i--;
            this.a = new double[a.length - i];
            System.arraycopy(a, i, this.a, 0, this.a.length);
        }
    }

    @Override
    public double apply(double t) {
        double x = a[0];
        for (int i = 1; i < a.length; i++) {
            x = x * t + a[i];
        }
        return x;
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            if (a.length == 1) {
                derivative = Constant.ZERO;
            } else {
                double[] da = new double[a.length - 1];
                for (int i = 0; i < da.length; i++) {
                    da[i] = (da.length - i) * a[i];
                }
                derivative = new Polynomial(da.length - 1, da);
            }
        }
        return derivative;
    }
}

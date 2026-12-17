package org.miui.animation.motion;

import java.util.Random;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.Function;
import org.miui.animation.function.Polynomial;
import org.miui.animation.motion.BaseMotion;

public class PerlinMotion extends BaseMotion {
    public static final Differentiable INTERPOLATOR = new Polynomial(3, -2, 3, 0, 0);
    public static final Differentiable INTERPOLATOR2 = new Polynomial(5, 6, -15, 10, 0, 0, 0);

    private final double duration;
    private final double range;
    private final Differentiable interpolator;

    private Differentiable function;

    public PerlinMotion(double duration, double range, Differentiable interpolator) {
        this.duration = duration;
        this.range = range;
        this.interpolator = interpolator;
    }

    @Override
    protected void onInitialXChanged() {
        super.onInitialXChanged();
        function = null;
    }

    @Override
    public Differentiable solve() {
        if (function == null) {
            function = solveInternal();
        }
        return function;
    }

    private Differentiable solveInternal() {
        return new PerlinFunction();
    };

    private class PerlinFunction implements Differentiable {
        private final Random r;
        private final long seed;
        private int currentStep;
        private double prevFrame;
        private double nextFrame;
        private Function derivative;

        PerlinFunction() {
            r = new Random();
            seed = r.nextLong();
            nextFrame = getFrame(1);
        }

        @Override
        public double apply(double t) {
            double d = t / duration;
            int step = (int) Math.floor(d);
            walk(step);
            return interpolator.apply(d - step) * (nextFrame - prevFrame) + prevFrame;
        }

        @Override
        public Function derivative() {
            if (derivative == null) {
                derivative = t -> {
                    double d = t / duration;
                    int step = (int) Math.floor(d);
                    walk(step);
                    return interpolator.derivative().apply(d - step) * (nextFrame - prevFrame);
                };
            }
            return derivative;
        }

        private void walk(int step) {
            while (currentStep > step) {
                --currentStep;
                nextFrame = prevFrame;
                prevFrame = getFrame(currentStep);
            }
            while (currentStep < step) {
                ++currentStep;
                prevFrame = nextFrame;
                nextFrame = getFrame(currentStep + 1);
            }
        }

        private double getFrame(int step) {
            if (step == 0) return 0;
            r.setSeed(seed + step);
            // the first number is not random enough, so skip it
            r.nextInt();
            return r.nextDouble() * range * 2 - range + getInitialX();
        }
    }
}

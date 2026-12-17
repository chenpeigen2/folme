package org.miui.animation.utils;

import android.view.animation.Interpolator;

public class SpringInterpolator implements Interpolator {

    private float dampingRatio;
    private float response;
    private float mass;
    private float acceleration; // when acceleration = 9.8f, that means the earth gravity
    private final double threshold = 1e-6;
    private final double animThreshold = 0.0005;
    private long fakeDuration = 1000;
    private long duration = 1000;
    private float inputScale = 1.0f;

    private double zeta;
    private double omega;
    private double p; // c / mass
    private double q; // k / mass
    private double g;
    private double xStar;
    private float velocity = 0.0f;

    private SpringSolution solution;

    public SpringInterpolator() {
        this(0.85f, 0.3f);
    }

    public SpringInterpolator(float damping, float response) {
        this(damping, response, 1.0f);
    }


    public SpringInterpolator(float damping, float response, float mass) {
        this(damping, response, mass, 0.0f);
    }

    public SpringInterpolator(float damping, float response, float mass, float acceleration) {
        this.dampingRatio = damping;
        this.response = response;
        this.mass = mass;
        this.acceleration = acceleration;
        updateParameters();
    }

    @Override
    public float getInterpolation(float input) {
        if (input == 1.0f) {
            return 1.0f;
        }
        float originOutput = input * inputScale; // (fakeDuration / 1000f) * input
        float output = (float) solution.x(originOutput);
        velocity = (float) solution.dX(originOutput);
        return output;
    }

    public float getDamping() {
        return dampingRatio;
    }

    public float getResponse() {
        return response;
    }

    public SpringInterpolator setDampingAndResponse(float damping, float response) {
        this.dampingRatio = damping;
        this.response = response;
        updateParameters();
        return this;
    }

    public SpringInterpolator setResponse(float response) {
        this.response = response;
        updateParameters();
        return this;
    }

    public SpringInterpolator setDamping(float damping) {
        this.dampingRatio = damping;
        updateParameters();
        return this;
    }

    public SpringInterpolator setMass(float mass)  {
        this.mass = mass;
        updateParameters();
        return this;
    }

    public SpringInterpolator setAcceleration(float acceleration)  {
        this.acceleration = acceleration;
        updateParameters();
        return this;
    }

    public SpringInterpolator setFakeDuration(long duration) {
        this.fakeDuration = duration;
        updateParameters();
        inputScale = fakeDuration / 1000f;
        return this;
    }

    public long getDuration() {
        return duration;
    }

    private void updateParameters() {
        zeta = dampingRatio;
        omega = 2 * Math.PI / response;
        // k is stiffness
        // 1. omega = sqrt(k / mass)
        // 2. k = omega^2 * mass
        double k = omega * omega * mass;
        // c is damp
        // 1. zeta = c / (2 * sqrt(k * mass))
        // 2. c = zeta * 2 * sqrt(k * mass)
        // change k to omega * omega * mass
        // 3. c = zeta * 2 * sqrt(omega * omega * mass * mass)
        // 4. c = 2 * zeta * omega * mass
        double c = 2 * zeta * omega * mass;
        // p = c / mass
        p = c / mass;
        // q = k / mass
        q = k / mass;
        g = acceleration;
        // 1. xStart = mass * g / k,  mass / k = 1 / q
        // 2. xStart = g / q
        xStar = -g / q + 1.0; // 1.0 is endPoint
        // 1. delta = p ^ 2 - 4 * q
        double delta = p * p - 4 * q;
        double deltaX = 0 - xStar; // initialX - xStar
        if (delta > 0) {
            solution = new OverDampingSolution(delta, deltaX, p, velocity, xStar);
        } else if (delta == 0) {
            solution = new CriticalDampingSolution(delta, deltaX, p, velocity, xStar);
        } else {
            solution = new UnderDampingSolution(delta, deltaX, p, velocity, xStar);
        }
        duration = (long) (solveDuration() * 1000f); // s to ms
        inputScale = duration / 1000f;
    }

    private double solveDuration() {
        if (g == 0) {
            float stepTime = 0.001f;
            float tr = 0;
            double dx = 0;
            double x = 0;
            // animThreshold 为截止精度
            while (Math.abs(x - 1.0) > animThreshold) {
                tr += stepTime;
                x = solution.x(tr);
                dx = solution.dX(tr);
                if (Math.abs(x - 1.0) <= animThreshold && dx <= animThreshold) {
                    break;
                }
            }
            return tr;
        }
        double e0 = solution.solve(0, q, g, xStar);
        double eStop = q * xStar * xStar;
        double eTh = (e0 - eStop) * threshold;
        // The following code is a bisection method to solve the stop time.
        // First, find the range of stop time.
        double tl = 0;
        double tr = 1;
        double e = solution.solve(tr, q, g, xStar);
        while (e > eStop + eTh) {
            tl = tr;
            tr = tr + 1;
            e = solution.solve(tr, q, g, xStar);
        }
        // Then, use bisection to solve the approximate time when the e comes to
        // [eStop - eTh, eStop + eTh].
        while (true) {
            double tm = (tl + tr) / 2;
            double em = solution.solve(tm, q, g, xStar);
            if (em > eStop + eTh) {
                tl = tm;
            } else if (em < eStop - eTh) {
                tr = tm;
            } else {
                // we prefer the less result
                tr = tm;
            }
            if (tr - tl < threshold) {
                return tr;
            }
        }
    }

    abstract static class SpringSolution {
        // According to energy conservation law, E = 1/2kx^2 + 1/2mv^2 - mgh.
        // So, the function takes e = 2E/m = qx^2 + v^2 - 2gh.
        double solve(double time, double q, double g, double xStar) {
            double x = x((float) time);
            double v = dX((float) time);
            return q * x * x + v * v - 2 * g * (x - xStar);
        }
        abstract double x(float time);
        abstract double dX(float time);
    }

    static class OverDampingSolution extends SpringSolution {
        private final double c1;
        private final double c2;
        private final double r1;
        private final double r2;
        private final double xStar;

        OverDampingSolution(double delta, double deltaX, double p, double velocity, double xStar) {
            double deltaRoot = Math.sqrt(delta);
            this.r1 = (deltaRoot - p) / 2;
            this.r2 = (-deltaRoot - p) / 2;
            this.c1 = (velocity - deltaX * r2) / deltaRoot;
            this.c2 = -(velocity - deltaX * r1) / deltaRoot;
            this.xStar = xStar;
        }
        @Override
        double x(float time) {
            return c1 * Math.exp(r1 * time) + c2 * Math.exp(r2 * time) + xStar;
        }

        @Override
        double dX(float time) {
            return c1 * r1 * Math.exp(r1 * time) + c2 * r2 * Math.exp(r2 * time);
        }
    }

    static class CriticalDampingSolution extends SpringSolution {
        private final double c1;
        private final double c2;
        private final double r;
        private final double xStar;

        CriticalDampingSolution(double delta, double deltaX, double p, double velocity, double xStar) {
            this.r = -p / 2;
            this.c1 = deltaX;
            this.c2 = velocity - deltaX * r;
            this.xStar = xStar;
        }
        @Override
        double x(float time) {
            return (c1 + c2 * time) * Math.exp(r * time) + xStar;
        }

        @Override
        double dX(float time) {
            return (c1 * r + c2 * (r * time + 1)) * Math.exp(r * time);
        }
    }

    static class UnderDampingSolution extends SpringSolution {
        private final double c1;
        private final double c2;
        private final double alpha;
        private final double beta;
        private final double xStar;

        UnderDampingSolution(double delta, double deltaX, double p, double velocity, double xStar) {
            // alpha, 衰减系数
            // 1. alpha = omega * zeta
            // 2. alpha = c / (2 * m); p = 2 / m
            // 3. alpha = p / 2; 因为实际使用时采用的是 - alpha * time，这里直接将 alpha 加上负号
            this.alpha = -p / 2;
            // beta, omega_d, 带阻尼频率(衰减频率)
            this.beta = Math.sqrt(-delta) / 2;
            this.c1 = deltaX;
            this.c2 = (velocity - deltaX * alpha) / beta;
            this.xStar = xStar;
        }
        @Override
        double x(float time) {
            return Math.exp(alpha * time) * (c1 * Math.cos(beta * time) + c2 * Math.sin(beta * time)) + xStar;
        }

        @Override
        double dX(float time) {
            return Math.exp(alpha * time) * (
                    (c1 * alpha + c2 * beta) * Math.cos(beta * time)
                            + (c2 * alpha - c1 * beta) * Math.sin(beta * time)
            );
        }
    }
}

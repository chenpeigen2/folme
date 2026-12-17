package org.miui.animation.motion;

public class AndroidFreeDampedMotion extends FreeDampedMotion implements AndroidMotion {
    private final double p;
    private final double g;

    private double threshold;
    private double finishTime;

    public AndroidFreeDampedMotion(double p, double g) {
        super(p, g);
        this.p = p;
        this.g = g;
    }

    @Override
    public void setThreshold(double threshold) {
        this.threshold = threshold;
        finishTime = Double.NaN;
    }

    @Override
    protected void onInitialXChanged() {
        super.onInitialXChanged();
        finishTime = Double.NaN;
    }

    @Override
    protected void onInitialVChanged() {
        super.onInitialVChanged();
        finishTime = Double.NaN;
    }

    /**
     * Get the stop time of the damping.
     * We use energy conservation law to calculate the stop time.
     * We assume that the damping is stopped when the energy is attenuated to {threshold} times
     * of the initial energy.
     * @return the stop time, from 0.
     */
    @Override
    public double finishTime() {
        if (Double.isNaN(finishTime)) {
            finishTime = solveFinishTime();
        }
        return finishTime;
    }

    private double solveFinishTime() {
        double superFinishTime = super.finishTime();
        if (superFinishTime == 0 || threshold == 0) {
            return superFinishTime;
        }
        return -Math.log(threshold) / p;
    }

    @Override
    public double stopPosition() {
        if (g == 0) {
            return getInitialX() + getInitialV() / p;
        }
        return solve().apply(finishTime());
    }
}

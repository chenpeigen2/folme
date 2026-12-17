package org.miui.animation.motion;

public abstract class BaseMotion implements Motion {
    private double initialX;
    private double initialV;

    @Override
    public final void setInitialX(double initialX) {
        if (this.initialX != initialX) {
            this.initialX = initialX;
            onInitialXChanged();
        }
    }

    @Override
    public final void setInitialV(double initialV) {
        if (this.initialV != initialV) {
            this.initialV = initialV;
            onInitialVChanged();
        }
    }

    @Override
    public double getInitialX() {
        return initialX;
    }

    @Override
    public double getInitialV() {
        return initialV;
    }

    protected void onInitialXChanged() {

    }

    protected void onInitialVChanged() {

    }
}

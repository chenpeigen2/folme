package org.miui.animation.physics;

import org.miui.animation.physics.DynamicAnimation;

/* loaded from: classes2.dex */
public final class SpringStepForce extends SpringForce {
    @Override // org.miui.animation.physics.SpringForce
    public void init() {
        if (this.mInitialized) {
            return;
        }
        if (this.mFinalPosition == Double.MAX_VALUE) {
            throw new IllegalStateException("Error: Final position of the spring must be set before the animation starts");
        }
        this.mDampedFreq = Math.min(this.mNaturalFreq * 2.0d * this.mDampingRatio, 60.0d);
        this.mInitialized = true;
    }

    @Override // org.miui.animation.physics.SpringForce
    public DynamicAnimation.MassState updateValues(double value, double velocity, long timeNanos) {
        init();
        double d3 = timeNanos / 1.0E9d;
        double stiffness = ((1.0d - (this.mDampedFreq * d3)) * velocity) + (getStiffness() * (this.mFinalPosition - value) * d3);
        DynamicAnimation.MassState massState = this.mMassState;
        massState.mValue = (float) (value + ((velocity + stiffness) * 0.5d * d3));
        massState.mVelocity = (float) stiffness;
        return massState;
    }
}

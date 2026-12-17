package org.miui.animation.physics;

import org.miui.animation.physics.DynamicAnimation;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.FloatValueHolder;

/* loaded from: classes2.dex */
public final class FlingAnimation extends DynamicAnimation<FlingAnimation> {
    private final DragForce mFlingForce;

    public FlingAnimation(FloatValueHolder floatValueHolder) {
        super(floatValueHolder);
        DragForce dragForce = new DragForce();
        this.mFlingForce = dragForce;
        dragForce.setValueThreshold(getValueThreshold());
    }

    public <K> FlingAnimation(K k, FloatProperty<K> floatProperty) {
        super(k, floatProperty);
        DragForce dragForce = new DragForce();
        this.mFlingForce = dragForce;
        dragForce.setValueThreshold(getValueThreshold());
    }

    public FlingAnimation setFriction(float friction) {
        if (friction <= 0.0f) {
            throw new IllegalArgumentException("Friction must be positive");
        }
        this.mFlingForce.setFrictionScalar(friction);
        return this;
    }

    public float getFriction() {
        return this.mFlingForce.getFrictionScalar();
    }

    @Override // org.miui.animation.physics.DynamicAnimation
    public FlingAnimation setMinValue(float minValue) {
        super.setMinValue(minValue);
        return this;
    }

    @Override // org.miui.animation.physics.DynamicAnimation
    public FlingAnimation setMaxValue(float maxValue) {
        super.setMaxValue(maxValue);
        return this;
    }

    @Override // org.miui.animation.physics.DynamicAnimation
    public FlingAnimation setStartVelocity(float startVelocity) {
        super.setStartVelocity(startVelocity);
        return this;
    }

    @Override // org.miui.animation.physics.DynamicAnimation
    public boolean updateValueAndVelocity(long deltaT) {
        DynamicAnimation.MassState massStateUpdateValueAndVelocity = this.mFlingForce.updateValueAndVelocity(this.mValue, this.mVelocity, deltaT);
        float f = massStateUpdateValueAndVelocity.mValue;
        this.mValue = f;
        float f2 = massStateUpdateValueAndVelocity.mVelocity;
        this.mVelocity = f2;
        float f3 = this.mMinValue;
        if (f < f3) {
            this.mValue = f3;
            return true;
        }
        float f4 = this.mMaxValue;
        if (f <= f4) {
            return isAtEquilibrium(f, f2);
        }
        this.mValue = f4;
        return true;
    }

    @Override // org.miui.animation.physics.DynamicAnimation
    public float getAcceleration(float value, float velocity) {
        return this.mFlingForce.getAcceleration(value, velocity);
    }

    @Override // org.miui.animation.physics.DynamicAnimation
    public boolean isAtEquilibrium(float value, float velocity) {
        return value >= this.mMaxValue || value <= this.mMinValue || this.mFlingForce.isAtEquilibrium(value, velocity);
    }

    @Override // org.miui.animation.physics.DynamicAnimation
    public void setValueThreshold(float threshold) {
        this.mFlingForce.setValueThreshold(threshold);
    }

    public static final class DragForce implements Force {
        private static final float DEFAULT_FRICTION = -4.2f;
        private static final float VELOCITY_THRESHOLD_MULTIPLIER = 62.5f;
        private float mFriction;
        private final DynamicAnimation.MassState mMassState;
        private float mVelocityThreshold;

        private DragForce() {
            this.mFriction = -4.2f;
            this.mMassState = new DynamicAnimation.MassState();
        }

        public void setFrictionScalar(float frictionScalar) {
            this.mFriction = frictionScalar * (-4.2f);
        }

        public float getFrictionScalar() {
            return this.mFriction / (-4.2f);
        }

        public DynamicAnimation.MassState updateValueAndVelocity(float value, float velocity, long deltaT) {
            double d = deltaT / 1.0E9d;
            this.mMassState.mVelocity = (float) (velocity * Math.exp(this.mFriction * d));
            this.mMassState.mValue = (float) ((value - (velocity / this.mFriction)) + ((velocity / this.mFriction) * Math.exp(this.mFriction * d)));
            DynamicAnimation.MassState massState = this.mMassState;
            if (isAtEquilibrium(massState.mValue, massState.mVelocity)) {
                this.mMassState.mVelocity = 0.0f;
            }
            return this.mMassState;
        }

        @Override // org.miui.animation.physics.Force
        public float getAcceleration(float value, float velocity) {
            return velocity * this.mFriction;
        }

        @Override // org.miui.animation.physics.Force
        public boolean isAtEquilibrium(float value, float velocity) {
            return Math.abs(velocity) < this.mVelocityThreshold;
        }

        public void setValueThreshold(float threshold) {
            this.mVelocityThreshold = threshold * 62.5f;
        }
    }
}

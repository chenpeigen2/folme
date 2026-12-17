package org.miui.animation.physics;

import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.EaseManager;

/**
 * @hide
 */
public class EquilibriumChecker {

    /**
     * The minimum visible change in pixels that can be visible to users.
     */
    public static final float MIN_VISIBLE_CHANGE_PIXELS = 1f;
    /**
     * The minimum visible change in degrees that can be visible to users.
     */
    public static final float MIN_VISIBLE_CHANGE_ROTATION_DEGREES = 1f / 10f;
    /**
     * The minimum visible change in alpha that can be visible to users.
     */
    public static final float MIN_VISIBLE_CHANGE_ALPHA = 1f / 256f;
    /**
     * The minimum visible change in scale that can be visible to users.
     */
    public static final float MIN_VISIBLE_CHANGE_SCALE = 1f / 250f;

    public static final float VELOCITY_THRESHOLD_MULTIPLIER = 1000f / 60f;

    private static final float THRESHOLD_MULTIPLIER = 0.75f;

    private double mTargetValue = Double.MAX_VALUE;

    private float mValueThreshold;

    private float mVelocityThreshold;

    public void init(FloatProperty property, double targetValue) {
        mValueThreshold = property.getMinVisibleChange() * THRESHOLD_MULTIPLIER;
        mVelocityThreshold = mValueThreshold * VELOCITY_THRESHOLD_MULTIPLIER;
        mTargetValue = targetValue;
    }

    public boolean isAtEquilibrium(int easeStyle, double value, double velocity) {
        boolean isAt = isAt(value, mTargetValue);
        return (easeStyle != EaseManager.EaseStyleDef.SPRING_PHY || isAt)
                && easeStyle != EaseManager.EaseStyleDef.ACCELERATE
                && Math.abs(velocity) < mVelocityThreshold;
    }

    public float getVelocityThreshold() {
        return mVelocityThreshold;
    }

    private boolean isAt(double value, double target) {
        return (Math.abs(mTargetValue) == Float.MAX_VALUE
                || Math.abs(value - target) < mValueThreshold);
    }
}

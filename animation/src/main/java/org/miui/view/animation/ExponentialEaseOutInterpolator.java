/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始迅速，之后减速，运动曲线呈指数曲线。
 */
public class ExponentialEaseOutInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return (t == 1) ? 1 : (float) (-Math.pow(2, -10 * t) + 1);
    }
}
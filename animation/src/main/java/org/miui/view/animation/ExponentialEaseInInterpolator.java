/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始缓慢，之后加速，运动曲线呈指数曲线。
 */
public class ExponentialEaseInInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return (t == 0) ? 0 : (float) Math.pow(2, 10 * (t - 1));
    }
}
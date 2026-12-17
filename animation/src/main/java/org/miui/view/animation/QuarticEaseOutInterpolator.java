/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始迅速，之后减速，运动曲线呈四次曲线。
 */
public class QuarticEaseOutInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        t -= 1;
        return -(t * t * t * t - 1);
    }
}
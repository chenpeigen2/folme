/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始迅速，之后减速，运动曲线呈圆形。
 */
public class CirclularEaseOutInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        t -= 1;
        return (float) Math.sqrt(1 - t * t);
    }
}
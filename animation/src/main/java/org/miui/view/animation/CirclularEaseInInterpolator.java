/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始缓慢，之后加速，运动曲线呈圆形。
 */
public class CirclularEaseInInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return -(float) (Math.sqrt(1 - t * t) - 1);
    }
}
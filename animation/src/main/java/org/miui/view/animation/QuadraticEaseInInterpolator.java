/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始缓慢，之后加速，运动曲线呈二次曲线。
 */
public class QuadraticEaseInInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return t * t;
    }
}
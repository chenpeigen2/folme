/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始和结束缓慢，中段快速通过，运动曲线呈五次曲线。
 */
public class QuinticEaseInInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return t * t * t * t * t;
    }
}
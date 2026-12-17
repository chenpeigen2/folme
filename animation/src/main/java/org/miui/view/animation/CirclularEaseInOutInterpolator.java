/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始和结束缓慢，中段快速通过，运动曲线呈圆形。
 */
public class CirclularEaseInOutInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        t *= 2;
        if (t < 1) {
            return -0.5f * (float) (Math.sqrt(1 - t * t) - 1);
        }

        t -= 2;
        return 0.5f * (float) (Math.sqrt(1 - t * t) + 1);
    }
}
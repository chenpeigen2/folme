/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始和结束缓慢，中段快速通过，运动曲线呈指数曲线。
 */
public class ExponentialEaseInOutInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        if (t == 0) {
            return 0;
        }
        if (t == 1) {
            return 1;
        }

        t *= 2;
        if (t < 1) {
            return 0.5f * (float) Math.pow(2, 10 * (t - 1));
        }

        t -= 1;
        return 0.5f * (float) (-Math.pow(2, -10 * t) + 2);
    }
}
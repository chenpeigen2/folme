/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始加速，在结束时发生弹跳。
 */
public class BounceEaseOutInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        if (t < (1 / 2.75)) {
            return 7.5625f * t * t;
        } else if (t < (2 / 2.75)) {
            t -= (1.5 / 2.75);
            return 7.5625f * t * t + 0.75f;
        } else if (t < (2.5 / 2.75)) {
            t -= (2.25 / 2.75);
            return 7.5625f * t * t + 0.9375f;
        } else {
            t -= (2.625 / 2.75);
            return 7.5625f * t * t + 0.984375f;
        }
    }
}
/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始回退一些，之后加速且超过目标值，最后回退到目标值。
 */
public class BackEaseInOutInterpolator implements Interpolator {
    private final float mOvershot;

    /**
     * overshot 默认为0
     * @see #BackEaseInOutInterpolator(float)
     */
    public BackEaseInOutInterpolator() {
        this(0);
    }

    /**
     * @param overshot 回退的量，值越趋近于0，越接近简单的加速/减速运动；如果赋值为0，会被替换为默认值：1.70158f
     */
    public BackEaseInOutInterpolator(float overshot) {
        mOvershot = overshot;
    }

    @Override
    public float getInterpolation(float t) {
        float s = mOvershot == 0 ? 1.70158f : mOvershot;

        t *= 2;
        if (t < 1) {
            s *= (1.525);
            return 0.5f * (t * t * ((s + 1) * t - s));
        }

        t -= 2;
        s *= (1.525);
        return 0.5f * (t * t * ((s + 1) * t + s) + 2);
    }
}
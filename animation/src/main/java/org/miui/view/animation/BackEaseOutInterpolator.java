/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始加速，之后超过目标值，最后回退到目标值。
 */
public class BackEaseOutInterpolator implements Interpolator {
    private final float mOvershot;

    /**
     * overshot 默认为0
     * @see #BackEaseOutInterpolator(float)
     */
    public BackEaseOutInterpolator() {
        this(0);
    }

    /**
     * @param overshot 回退的量，值越趋近于0，越接近简单的加速/减速运动；如果赋值为0，会被替换为默认值：1.70158f。
     */
    public BackEaseOutInterpolator(float overshot) {
        mOvershot = overshot;
    }

    @Override
    public float getInterpolation(float t) {
        float s = mOvershot == 0 ? 1.70158f : mOvershot;
        t -= 1;
        return (t * t * ((s + 1) * t + s) + 1);
    }
}
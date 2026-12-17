/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始发生弹簧往复，之后加速。
 */
public class ElasticEaseInInterpolator implements Interpolator {
    private final float mAmplitude;
    private final float mPeriod;

    /**
     * amplitude, period 默认为0
     * @see #ElasticEaseInInterpolator(float, float)
     */
    public ElasticEaseInInterpolator() {
        this(0, 0);
    }

    /**
     * @param amplitude 弹簧往复的幅度，值越大，往复幅度越大；如果赋值为0，会被替换为默认值：0.3f。
     * @param period 弹簧往复的次数，值越趋近于0，往复次数越多；如果赋值为0，会被替换为默认值：1；如果>1，会趋近简单的加速/减速运动。
     */
    public ElasticEaseInInterpolator(float amplitude, float period) {
        mAmplitude = amplitude;
        mPeriod = period;
    }

    @Override
    public float getInterpolation(float t) {
        float p = mPeriod;
        float a = mAmplitude;

        float s;
        if (t == 0) {
            return 0;
        }
        if (t == 1) {
            return 1;
        }
        if (p == 0) {
            p = 0.3f;
        }
        if (a == 0 || a < 1) {
            a = 1;
            s = p / 4;
        } else {
            s = (float) (p / (Math.PI * 2) * Math.asin(1 / a));
        }
        t -= 1;
        return -(float) (a * Math.pow(2, 10 * t) * Math.sin((t - s) * (Math.PI * 2) / p));
    }
}
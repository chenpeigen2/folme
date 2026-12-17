/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始迅速，之后减速，运动曲线呈正弦曲线。
 */
public class SineEaseOutInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return (float) Math.sin(t * (Math.PI / 2));
    }
}
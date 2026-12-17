/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始和结束缓慢，中段快速通过，运动曲线呈正弦曲线。
 */
public class SineEaseInInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return -(float) Math.cos(t * (Math.PI / 2)) + 1;
    }
}
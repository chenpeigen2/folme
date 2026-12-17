/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始发生弹跳，之后加速。
 */
public class BounceEaseInInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return 1 - new BounceEaseOutInterpolator().getInterpolation(1 - t);
    }
}
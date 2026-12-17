/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 开始和结束发生弹跳，中段快速通过。
 */
public class BounceEaseInOutInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        if (t < 0.5f) {
            return new BounceEaseInInterpolator().getInterpolation(t * 2) * 0.5f;
        } else {
            return new BounceEaseOutInterpolator().getInterpolation(t * 2 - 1) * 0.5f + 0.5f;
        }
    }
}
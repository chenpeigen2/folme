/**
 * Copyright (C) 2015, Xiaomi Inc. All rights reserved.
 */

package org.miui.view.animation;

import android.view.animation.Interpolator;

/**
 * 从始至终匀速
 */
public class LinearEaseNoneInterpolator implements Interpolator {
    @Override
    public float getInterpolation(float t) {
        return t;
    }
}
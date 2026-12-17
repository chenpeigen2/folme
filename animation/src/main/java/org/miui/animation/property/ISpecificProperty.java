/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.property;

/**
 * implementation of this interface is a specific property which can not get value from current
 * target view so it must be kept on AnimState.clear
 */
public interface ISpecificProperty {
    float getSpecificValue(float value);
}

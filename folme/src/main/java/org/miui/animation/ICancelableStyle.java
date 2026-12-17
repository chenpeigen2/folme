/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation;

import org.miui.animation.property.FloatProperty;

public interface ICancelableStyle {
    void cancel();
    void cancel(FloatProperty... properties);
    void cancel(String... propertyNames);
    void end(Object... properties);
}

/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation;

import org.miui.animation.base.AnimConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.physics.FactorOperator;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.EaseManager;

public interface IStateStyle extends IStateContainer {
    IStateStyle setTo(Object tag);
    IStateStyle setTo(Object tag, AnimConfig... oneTimeConfig);
    IStateStyle to(AnimConfig... oneTimeConfig);
    IStateStyle to(Object tag, AnimConfig... oneTimeConfig);
    IStateStyle then(Object tag, AnimConfig... oneTimeConfig);
    IStateStyle toWithInit(Object... propertyAndValues);

    @Deprecated
    IStateStyle fromTo(Object fromTag, Object toTag, AnimConfig... oneTimeConfig);

    IStateStyle setTo(Object... propertyAndValues);
    IStateStyle to(Object... propertyAndValues);
    long predictDuration(Object... propertyAndValues);
    IStateStyle then(Object... propertyAndValues);
    IStateStyle autoSetTo(Object... propertyAndValues);
    IStateStyle setFlags(long flag);

    // state configuration
    IStateStyle setup(Object tag);

    /**
     * @deprecated
     */
    IStateStyle set(Object tag);

    /**
     * @deprecated
     */
    IStateStyle addListener(TransitionListener listener);
    /**
     * @deprecated
     */
    IStateStyle removeListener(TransitionListener listener);
    IStateStyle addInitProperty(FloatProperty property, int value);
    IStateStyle addInitProperty(FloatProperty property, float value);
    IStateStyle addInitProperty(String propertyName, int value);
    IStateStyle addInitProperty(String propertyName, float value);
    IStateStyle add(FloatProperty property, int value);
    IStateStyle add(FloatProperty property, int value, long flag);
    IStateStyle add(FloatProperty property, float value);
    IStateStyle add(FloatProperty property, float value, long flag);
    IStateStyle add(String propertyName, int value);
    IStateStyle add(String propertyName, int value, long flag);
    IStateStyle add(String propertyName, float value);
    IStateStyle add(String propertyName, float value, long flag);
    IStateStyle setConfig(AnimConfig config, FloatProperty... properties);
    /**
     * @deprecated
     */
    IStateStyle setEase(EaseManager.EaseStyle ease, FloatProperty... properties);
    /**
     * @deprecated
     */
    IStateStyle setEase(int style, float... factors);
    /**
     * @deprecated
     */
    IStateStyle setEase(FloatProperty property, int style, float... factors);
    IStateStyle setEase(int style, FactorOperator... faOperators);

    AnimState getCurrentState();
    float getPredictValue(FloatProperty property, float... friction);
    float getPredictFriction(FloatProperty property, float targetValue);

    /**
     * @hide
     */
    IStateStyle setTransitionFlags(long flags, FloatProperty... properties);
}

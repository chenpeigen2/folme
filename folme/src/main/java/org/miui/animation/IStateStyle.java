package org.miui.animation;

import org.miui.animation.base.AnimConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.physics.FactorOperator;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.EaseManager;

/* loaded from: classes2.dex */
public interface IStateStyle extends FolmeStyle, IStateContainer {
    IStateStyle add(String propertyName, float value);

    IStateStyle add(String propertyName, float value, long flag);

    IStateStyle add(String propertyName, int value);

    IStateStyle add(String propertyName, int value, long flag);

    IStateStyle add(FloatProperty floatProperty, float value);

    IStateStyle add(FloatProperty floatProperty, float value, long flag);

    IStateStyle add(FloatProperty floatProperty, int value);

    IStateStyle add(FloatProperty floatProperty, int value, long flag);

    IStateStyle addInitProperty(String propertyName, float value);

    IStateStyle addInitProperty(String propertyName, int value);

    IStateStyle addInitProperty(FloatProperty floatProperty, float value);

    IStateStyle addInitProperty(FloatProperty floatProperty, int value);

    IStateStyle addListener(TransitionListener transitionListener);

    void cancel(AnimState animState);

    AnimState getCurrentState();

    float getPredictFriction(FloatProperty floatProperty, float targetValue);

    float getPredictValue(FloatProperty floatProperty, float... friction);

    IStateStyle removeListener(TransitionListener transitionListener);

    IStateStyle set(Object tag);

    IStateStyle setConfig(AnimConfig animConfig, FloatProperty... floatPropertyArr);

    IStateStyle setEase(int style, float... factors);

    IStateStyle setEase(int style, FactorOperator... factorOperatorArr);

    IStateStyle setEase(FloatProperty floatProperty, int style, float... factors);

    IStateStyle setEase(EaseManager.EaseStyle easeStyle, FloatProperty... floatPropertyArr);

    IStateStyle setTransitionFlags(long flags, FloatProperty... floatPropertyArr);
}

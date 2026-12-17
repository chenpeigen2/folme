/**
 * Copyright (C) 2024, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation;

import androidx.annotation.NonNull;

import org.miui.animation.motion.Motion;
import org.miui.animation.physics.FactorOperator;
import org.miui.animation.utils.EaseManager;

public interface FolmeEase {

    String FRICTION = "friction";
    String ACCELERATE = "accelerate";
    String SPRING = "spring";
    String DURATION = "duration";
    String SPRING_FUNCTION = "functionSpring";
    String SPRING_LEGACY = "classicSpring";
    String LINEAR = "linear";
    String QUAD_IN = "quadIn";
    String QUAD_OUT = "quadOut";
    String QUAD_INOUT = "quadInOut";
    String CUBIC_IN = "cubicIn";
    String CUBIC_OUT = "cubicOut";
    String CUBIC_INOUT = "cubicInOut";
    String QUART_IN = "quartIn";
    String QUART_OUT = "quartOut";
    String QUART_INOUT = "quartInOut";
    String QUINT_IN = "quintIn";
    String QUINT_OUT = "quintOut";
    String QUINT_INOUT = "quintInOut";
    String SINE_IN = "sineIn";
    String SINE_OUT = "sineOut";
    String SINE_INOUT = "sineInOut";
    String EXPO_IN = "expoIn";
    String EXPO_OUT = "expoOut";
    String EXPO_INOUT = "expoInOut";
    String DECELERATE = "decelerate";
    String ACCELERATE_DECELERATE = "accelerateDecelerate";
    String ACCELERATE_INTERPOLATOR = "accelerateInterpolator";
    String BOUNCE = "bounce";
    String BOUNCE_EASE_IN = "bounceEaseIn";
    String BOUNCE_EASE_OUT = "bounceEaseOut";
    String BOUNCE_EASE_INOUT = "bounceEaseInOut";
    String BEZIER = "bezier";
    String SPRING_GRAVITY = "springGravity";
    String DAMPING = "damping";
    String PERLIN = "perlin";
    String PERLIN2 = "perlin2";

    static EaseManager.EaseStyle friction(float factor) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.FRICTION, factor);
    }

    static EaseManager.EaseStyle friction(FactorOperator factor) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.FRICTION, factor);
    }

    static EaseManager.EaseStyle accelerate(float factor) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.ACCELERATE, factor);
    }

    static EaseManager.EaseStyle accelerate(FactorOperator factor) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.ACCELERATE, factor);
    }

    static EaseManager.EaseStyle spring(float damping, float response) {
        return spring(damping, response, 1.0f);
    }

    static EaseManager.EaseStyle spring(float damping, float response, float mass) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_PHY, damping, response, mass);
    }

    static EaseManager.EaseStyle spring(FactorOperator damping, FactorOperator response, FactorOperator mass) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_PHY, damping, response, mass);
    }

    static EaseManager.EaseStyle springLegacy(float duration, float damping, float response) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING, duration, damping, response);
    }

    static EaseManager.EaseStyle springFunction(float damping, float response) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_FUNCTION, damping, response);
    }

    static EaseManager.EaseStyle bezier(long duration, float x1, float y1, float x2, float y2) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.BEZIER,
                (double) duration, x1, y1, x2, y2);
    }

    static EaseManager.EaseStyle bezier(float x1, float y1, float x2, float y2, long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.BEZIER,
                (double) duration, x1, y1, x2, y2);
    }

    static EaseManager.EaseStyle linear(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.LINEAR, duration);
    }

    static EaseManager.EaseStyle quadIn(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUAD_IN, duration);
    }

    static EaseManager.EaseStyle quadOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUAD_OUT, duration);
    }

    static EaseManager.EaseStyle quadInOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUAD_INOUT, duration);
    }

    static EaseManager.EaseStyle cubicIn(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.CUBIC_IN, duration);
    }

    static EaseManager.EaseStyle cubicOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.CUBIC_OUT, duration);
    }

    static EaseManager.EaseStyle cubicInOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.CUBIC_INOUT, duration);
    }

    static EaseManager.EaseStyle quartIn(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUART_IN, duration);
    }

    static EaseManager.EaseStyle quartOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUART_OUT, duration);
    }

    static EaseManager.EaseStyle quartInOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUART_INOUT, duration);
    }

    static EaseManager.EaseStyle quintIn(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUINT_IN, duration);
    }

    static EaseManager.EaseStyle quintOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUINT_OUT, duration);
    }

    static EaseManager.EaseStyle quintInOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.QUINT_INOUT, duration);
    }

    static EaseManager.EaseStyle sinIn(long duration) {
        return sineIn(duration);
    }

    static EaseManager.EaseStyle sineIn(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.SINE_IN, duration);
    }

    static EaseManager.EaseStyle sinOut(long duration) {
        return sineOut(duration);
    }

    static EaseManager.EaseStyle sineOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.SINE_OUT, duration);
    }

    static EaseManager.EaseStyle sinInOut(long duration) {
        return sineInOut(duration);
    }

    static EaseManager.EaseStyle sineInOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.SINE_INOUT, duration);
    }

    static EaseManager.EaseStyle expoIn(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.EXPO_IN, duration);
    }

    static EaseManager.EaseStyle expoOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.EXPO_OUT, duration);
    }

    static EaseManager.EaseStyle expoInOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.EXPO_INOUT, duration);
    }

    static EaseManager.EaseStyle decelerate(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.DECELERATE, duration);
    }

    static EaseManager.EaseStyle accelerateDecelerate(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.ACCELERATE_DECELERATE, duration);
    }

    static EaseManager.EaseStyle accelerateInterpolator(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.ACCELERATE_INTERPOLATOR, duration);
    }

    static EaseManager.EaseStyle bounce(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.BOUNCE, duration);
    }

    static EaseManager.EaseStyle bounceEaseIn(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.BOUNCE_EASE_IN, duration);
    }

    static EaseManager.EaseStyle bounceEaseOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.BOUNCE_EASE_OUT, duration);
    }

    static EaseManager.EaseStyle bounceEaseInOut(long duration) {
        return EaseManager.getStyle(EaseManager.EaseStyleDef.BOUNCE_EASE_INOUT, duration);
    }

    static int getStyleDef(@NonNull String name) {
        if (name.equals(SPRING)) {
            return EaseManager.EaseStyleDef.SPRING_PHY;
        } else if (name.equals(SPRING_GRAVITY)) {
            return EaseManager.EaseStyleDef.SPRING_GRAVITY;
        } else if (name.equals(ACCELERATE)) {
            return EaseManager.EaseStyleDef.ACCELERATE;
        } else if (name.equals(FRICTION)) {
            return EaseManager.EaseStyleDef.FRICTION;
        } else if (name.equals(SPRING_LEGACY)) {
            return EaseManager.EaseStyleDef.SPRING;
        } else if (name.equals(SPRING_FUNCTION)) {
            return EaseManager.EaseStyleDef.SPRING_FUNCTION;
        } else if (name.equals(DURATION)) {
            return EaseManager.EaseStyleDef.DURATION;
        } else if (name.equals(LINEAR)) {
            return EaseManager.EaseStyleDef.LINEAR;
        } else if (name.equals(QUAD_IN)) {
            return EaseManager.EaseStyleDef.QUAD_IN;
        } else if (name.equals(QUAD_OUT)) {
            return EaseManager.EaseStyleDef.QUAD_OUT;
        } else if (name.equals(QUAD_INOUT)) {
            return EaseManager.EaseStyleDef.QUAD_INOUT;
        } else if (name.equals(CUBIC_IN)) {
            return EaseManager.EaseStyleDef.CUBIC_IN;
        } else if (name.equals(CUBIC_OUT)) {
            return EaseManager.EaseStyleDef.CUBIC_OUT;
        } else if (name.equals(CUBIC_INOUT)) {
            return EaseManager.EaseStyleDef.CUBIC_INOUT;
        } else if (name.equals(QUART_IN)) {
            return EaseManager.EaseStyleDef.QUART_IN;
        } else if (name.equals(QUART_OUT)) {
            return EaseManager.EaseStyleDef.QUART_OUT;
        } else if (name.equals(QUART_INOUT)) {
            return EaseManager.EaseStyleDef.QUART_INOUT;
        } else if (name.equals(QUINT_IN)) {
            return EaseManager.EaseStyleDef.QUINT_IN;
        } else if (name.equals(QUINT_OUT)) {
            return EaseManager.EaseStyleDef.QUINT_OUT;
        } else if (name.equals(QUINT_INOUT)) {
            return EaseManager.EaseStyleDef.QUINT_INOUT;
        } else if (name.equals(SINE_IN)) {
            return EaseManager.EaseStyleDef.SINE_IN;
        } else if (name.equals(SINE_OUT)) {
            return EaseManager.EaseStyleDef.SINE_OUT;
        } else if (name.equals(SINE_INOUT)) {
            return EaseManager.EaseStyleDef.SINE_INOUT;
        } else if (name.equals(EXPO_IN)) {
            return EaseManager.EaseStyleDef.EXPO_IN;
        } else if (name.equals(EXPO_OUT)) {
            return EaseManager.EaseStyleDef.EXPO_OUT;
        } else if (name.equals(EXPO_INOUT)) {
            return EaseManager.EaseStyleDef.EXPO_INOUT;
        } else if (name.equals(DECELERATE)) {
            return EaseManager.EaseStyleDef.DECELERATE;
        } else if (name.equals(ACCELERATE_INTERPOLATOR)) {
            return EaseManager.EaseStyleDef.ACCELERATE_INTERPOLATOR;
        } else if (name.equals(ACCELERATE_DECELERATE)) {
            return EaseManager.EaseStyleDef.ACCELERATE_DECELERATE;
        } else if (name.equals(BOUNCE)) {
            return EaseManager.EaseStyleDef.BOUNCE;
        } else if (name.equals(BOUNCE_EASE_IN)) {
            return EaseManager.EaseStyleDef.BOUNCE_EASE_IN;
        } else if (name.equals(BOUNCE_EASE_OUT)) {
            return EaseManager.EaseStyleDef.BOUNCE_EASE_OUT;
        } else if (name.equals(BOUNCE_EASE_INOUT)) {
            return EaseManager.EaseStyleDef.BOUNCE_EASE_INOUT;
        } else {
            return EaseManager.EaseStyleDef.SPRING;
        }
    }

    static String getStyleName(int style) {
        switch (style) {
            case EaseManager.EaseStyleDef.SPRING_PHY:
                return SPRING;
            case EaseManager.EaseStyleDef.ACCELERATE:
                return ACCELERATE;
            case EaseManager.EaseStyleDef.FRICTION:
                return FRICTION;
            case EaseManager.EaseStyleDef.SPRING:
                return SPRING_LEGACY;
            case EaseManager.EaseStyleDef.SPRING_FUNCTION:
                return SPRING_FUNCTION;
            case EaseManager.EaseStyleDef.BEZIER:
                return BEZIER;
            case EaseManager.EaseStyleDef.DAMPING:
                return DAMPING;
            case EaseManager.EaseStyleDef.PERLIN:
                return PERLIN;
            case EaseManager.EaseStyleDef.PERLIN2:
                return PERLIN2;
            case EaseManager.EaseStyleDef.DURATION:
                return DURATION;
            case EaseManager.EaseStyleDef.LINEAR:
                return LINEAR;
            case EaseManager.EaseStyleDef.QUAD_IN:
                return QUAD_IN;
            case EaseManager.EaseStyleDef.QUAD_OUT:
                return QUAD_OUT;
            case EaseManager.EaseStyleDef.QUAD_INOUT:
                return QUAD_INOUT;
            case EaseManager.EaseStyleDef.CUBIC_IN:
                return CUBIC_IN;
            case EaseManager.EaseStyleDef.CUBIC_OUT:
                return CUBIC_OUT;
            case EaseManager.EaseStyleDef.CUBIC_INOUT:
                return CUBIC_INOUT;
            case EaseManager.EaseStyleDef.QUART_IN:
                return QUART_IN;
            case EaseManager.EaseStyleDef.QUART_OUT:
                return QUART_OUT;
            case EaseManager.EaseStyleDef.QUART_INOUT:
                return QUART_INOUT;
            case EaseManager.EaseStyleDef.QUINT_IN:
                return QUINT_IN;
            case EaseManager.EaseStyleDef.QUINT_OUT:
                return QUINT_OUT;
            case EaseManager.EaseStyleDef.QUINT_INOUT:
                return QUINT_INOUT;
            case EaseManager.EaseStyleDef.SINE_IN:
                return SINE_IN;
            case EaseManager.EaseStyleDef.SINE_OUT:
                return SINE_OUT;
            case EaseManager.EaseStyleDef.SINE_INOUT:
                return SINE_INOUT;
            case EaseManager.EaseStyleDef.EXPO_IN:
                return EXPO_IN;
            case EaseManager.EaseStyleDef.EXPO_OUT:
                return EXPO_OUT;
            case EaseManager.EaseStyleDef.EXPO_INOUT:
                return EXPO_INOUT;
            case EaseManager.EaseStyleDef.DECELERATE:
                return DECELERATE;
            case EaseManager.EaseStyleDef.ACCELERATE_INTERPOLATOR:
                return ACCELERATE_INTERPOLATOR;
            case EaseManager.EaseStyleDef.ACCELERATE_DECELERATE:
                return ACCELERATE_DECELERATE;
            case EaseManager.EaseStyleDef.BOUNCE:
                return BOUNCE;
            case EaseManager.EaseStyleDef.BOUNCE_EASE_IN:
                return BOUNCE_EASE_IN;
            case EaseManager.EaseStyleDef.BOUNCE_EASE_OUT:
                return BOUNCE_EASE_OUT;
            case EaseManager.EaseStyleDef.BOUNCE_EASE_INOUT:
                return BOUNCE_EASE_INOUT;
            default:
                return "UNKNOWN";
        }
    }

    Motion newMotion();

    static FolmeEase get(int style, double... params) {
        return EaseManager.getEasing(style, params);
    }

}

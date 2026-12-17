package org.miui.animation;

import androidx.annotation.NonNull;
import org.miui.animation.motion.Motion;
import org.miui.animation.physics.FactorOperator;
import org.miui.animation.utils.EaseManager;

/* loaded from: classes2.dex */
public interface FolmeEase {
    public static final String ACCELERATE = "accelerate";
    public static final String ACCELERATE_DECELERATE = "accelerateDecelerate";
    public static final String ACCELERATE_INTERPOLATOR = "accelerateInterpolator";
    public static final String BEZIER = "bezier";
    public static final String BOUNCE = "bounce";
    public static final String BOUNCE_EASE_IN = "bounceEaseIn";
    public static final String BOUNCE_EASE_INOUT = "bounceEaseInOut";
    public static final String BOUNCE_EASE_OUT = "bounceEaseOut";
    public static final String CUBIC_IN = "cubicIn";
    public static final String CUBIC_INOUT = "cubicInOut";
    public static final String CUBIC_OUT = "cubicOut";
    public static final String DAMPING = "damping";
    public static final String DECELERATE = "decelerate";
    public static final String DURATION = "duration";
    public static final String EXPO_IN = "expoIn";
    public static final String EXPO_INOUT = "expoInOut";
    public static final String EXPO_OUT = "expoOut";
    public static final String FRICTION = "friction";
    public static final String LINEAR = "linear";
    public static final String PERLIN = "perlin";
    public static final String PERLIN2 = "perlin2";
    public static final String QUAD_IN = "quadIn";
    public static final String QUAD_INOUT = "quadInOut";
    public static final String QUAD_OUT = "quadOut";
    public static final String QUART_IN = "quartIn";
    public static final String QUART_INOUT = "quartInOut";
    public static final String QUART_OUT = "quartOut";
    public static final String QUINT_IN = "quintIn";
    public static final String QUINT_INOUT = "quintInOut";
    public static final String QUINT_OUT = "quintOut";
    public static final String SINE_IN = "sineIn";
    public static final String SINE_INOUT = "sineInOut";
    public static final String SINE_OUT = "sineOut";
    public static final String SPRING = "spring";
    public static final String SPRING_FUNCTION = "functionSpring";
    public static final String SPRING_GRAVITY = "springGravity";
    public static final String SPRING_LEGACY = "classicSpring";

    Motion newMotion();

    static EaseManager.EaseStyle friction(float factor) {
        return EaseManager.getStyle(-4, factor);
    }

    static EaseManager.EaseStyle friction(FactorOperator factorOperator) {
        return EaseManager.getStyle(-4, factorOperator);
    }

    static EaseManager.EaseStyle accelerate(float factor) {
        return EaseManager.getStyle(-3, factor);
    }

    static EaseManager.EaseStyle accelerate(FactorOperator factorOperator) {
        return EaseManager.getStyle(-3, factorOperator);
    }

    static EaseManager.EaseStyle spring(float damping, float response) {
        return spring(damping, response, 1.0f);
    }

    static EaseManager.EaseStyle spring(float damping, float response, float mass) {
        return EaseManager.getStyle(-2, damping, response, mass);
    }

    static EaseManager.EaseStyle spring(FactorOperator factorOperator, FactorOperator factorOperator2, FactorOperator factorOperator3) {
        return EaseManager.getStyle(-2, factorOperator, factorOperator2, factorOperator3);
    }

    static EaseManager.EaseStyle springLegacy(float duration, float damping, float response) {
        return EaseManager.getStyle(0, duration, damping, response);
    }

    static EaseManager.EaseStyle springFunction(float damping, float response) {
        return EaseManager.getStyle(102, damping, response);
    }

    static EaseManager.EaseStyle bezier(long duration, float x1, float y1, float x2, float y2) {
        return EaseManager.getStyle(100, duration, x1, y1, x2, y2);
    }

    static EaseManager.EaseStyle bezier(float x1, float y1, float x2, float y2, long duration) {
        return EaseManager.getStyle(100, duration, x1, y1, x2, y2);
    }

    static EaseManager.EaseStyle linear(long duration) {
        return EaseManager.getStyle(1, duration);
    }

    static EaseManager.EaseStyle quadIn(long duration) {
        return EaseManager.getStyle(2, duration);
    }

    static EaseManager.EaseStyle quadOut(long duration) {
        return EaseManager.getStyle(3, duration);
    }

    static EaseManager.EaseStyle quadInOut(long duration) {
        return EaseManager.getStyle(4, duration);
    }

    static EaseManager.EaseStyle cubicIn(long duration) {
        return EaseManager.getStyle(5, duration);
    }

    static EaseManager.EaseStyle cubicOut(long duration) {
        return EaseManager.getStyle(6, duration);
    }

    static EaseManager.EaseStyle cubicInOut(long duration) {
        return EaseManager.getStyle(7, duration);
    }

    static EaseManager.EaseStyle quartIn(long duration) {
        return EaseManager.getStyle(8, duration);
    }

    static EaseManager.EaseStyle quartOut(long duration) {
        return EaseManager.getStyle(9, duration);
    }

    static EaseManager.EaseStyle quartInOut(long duration) {
        return EaseManager.getStyle(10, duration);
    }

    static EaseManager.EaseStyle quintIn(long duration) {
        return EaseManager.getStyle(11, duration);
    }

    static EaseManager.EaseStyle quintOut(long duration) {
        return EaseManager.getStyle(12, duration);
    }

    static EaseManager.EaseStyle quintInOut(long duration) {
        return EaseManager.getStyle(13, duration);
    }

    static EaseManager.EaseStyle sinIn(long duration) {
        return sineIn(duration);
    }

    static EaseManager.EaseStyle sineIn(long duration) {
        return EaseManager.getStyle(14, duration);
    }

    static EaseManager.EaseStyle sinOut(long duration) {
        return sineOut(duration);
    }

    static EaseManager.EaseStyle sineOut(long duration) {
        return EaseManager.getStyle(15, duration);
    }

    static EaseManager.EaseStyle sinInOut(long duration) {
        return sineInOut(duration);
    }

    static EaseManager.EaseStyle sineInOut(long duration) {
        return EaseManager.getStyle(16, duration);
    }

    static EaseManager.EaseStyle expoIn(long duration) {
        return EaseManager.getStyle(17, duration);
    }

    static EaseManager.EaseStyle expoOut(long duration) {
        return EaseManager.getStyle(18, duration);
    }

    static EaseManager.EaseStyle expoInOut(long duration) {
        return EaseManager.getStyle(19, duration);
    }

    static EaseManager.EaseStyle decelerate(float f, long j) {
        return EaseManager.getStyle(20, j, f);
    }

    static EaseManager.EaseStyle decelerate(long duration) {
        return EaseManager.getStyle(20, duration);
    }

    static EaseManager.EaseStyle accelerateDecelerate(long duration) {
        return EaseManager.getStyle(21, duration);
    }

    static EaseManager.EaseStyle accelerateInterpolator(float f, long j) {
        return EaseManager.getStyle(22, j, f);
    }

    static EaseManager.EaseStyle accelerateInterpolator(long duration) {
        return EaseManager.getStyle(22, duration);
    }

    static EaseManager.EaseStyle bounce(long duration) {
        return EaseManager.getStyle(23, duration);
    }

    static EaseManager.EaseStyle bounceEaseIn(long duration) {
        return EaseManager.getStyle(24, duration);
    }

    static EaseManager.EaseStyle bounceEaseOut(long duration) {
        return EaseManager.getStyle(25, duration);
    }

    static EaseManager.EaseStyle bounceEaseInOut(long duration) {
        return EaseManager.getStyle(26, duration);
    }

    static int getStyleDef(@NonNull String name) {
        if (name.equals("spring")) {
            return -2;
        }
        if (name.equals("springGravity")) {
            return 101;
        }
        if (name.equals("accelerate")) {
            return -3;
        }
        if (name.equals("friction")) {
            return -4;
        }
        if (name.equals("classicSpring")) {
            return 0;
        }
        if (name.equals("functionSpring")) {
            return 102;
        }
        if (name.equals("duration")) {
            return -1;
        }
        if (name.equals("linear")) {
            return 1;
        }
        if (name.equals("quadIn")) {
            return 2;
        }
        if (name.equals("quadOut")) {
            return 3;
        }
        if (name.equals("quadInOut")) {
            return 4;
        }
        if (name.equals("cubicIn")) {
            return 5;
        }
        if (name.equals("cubicOut")) {
            return 6;
        }
        if (name.equals("cubicInOut")) {
            return 7;
        }
        if (name.equals("quartIn")) {
            return 8;
        }
        if (name.equals("quartOut")) {
            return 9;
        }
        if (name.equals("quartInOut")) {
            return 10;
        }
        if (name.equals("quintIn")) {
            return 11;
        }
        if (name.equals("quintOut")) {
            return 12;
        }
        if (name.equals("quintInOut")) {
            return 13;
        }
        if (name.equals("sineIn")) {
            return 14;
        }
        if (name.equals("sineOut")) {
            return 15;
        }
        if (name.equals("sineInOut")) {
            return 16;
        }
        if (name.equals("expoIn")) {
            return 17;
        }
        if (name.equals("expoOut")) {
            return 18;
        }
        if (name.equals("expoInOut")) {
            return 19;
        }
        if (name.equals("decelerate")) {
            return 20;
        }
        if (name.equals("accelerateInterpolator")) {
            return 22;
        }
        if (name.equals("accelerateDecelerate")) {
            return 21;
        }
        if (name.equals("bounce")) {
            return 23;
        }
        if (name.equals("bounceEaseIn")) {
            return 24;
        }
        if (name.equals("bounceEaseOut")) {
            return 25;
        }
        return name.equals("bounceEaseInOut") ? 26 : 0;
    }

    static String getStyleName(int style) {
        if (style == 100) {
            return "bezier";
        }
        if (style == 102) {
            return "functionSpring";
        }
        if (style == 103) {
            return "damping";
        }
        if (style == 200) {
            return "perlin2";
        }
        if (style != 201) {
            switch (style) {
                case -4:
                    return "friction";
                case -3:
                    return "accelerate";
                case -2:
                    return "spring";
                case -1:
                    return "duration";
                case 0:
                    return "classicSpring";
                case 1:
                    return "linear";
                case 2:
                    return "quadIn";
                case 3:
                    return "quadOut";
                case 4:
                    return "quadInOut";
                case 5:
                    return "cubicIn";
                case 6:
                    return "cubicOut";
                case 7:
                    return "cubicInOut";
                case 8:
                    return "quartIn";
                case 9:
                    return "quartOut";
                case 10:
                    return "quartInOut";
                case 11:
                    return "quintIn";
                case 12:
                    return "quintOut";
                case 13:
                    return "quintInOut";
                case 14:
                    return "sineIn";
                case 15:
                    return "sineOut";
                case 16:
                    return "sineInOut";
                case 17:
                    return "expoIn";
                case 18:
                    return "expoOut";
                case 19:
                    return "expoInOut";
                case 20:
                    return "decelerate";
                case 21:
                    return "accelerateDecelerate";
                case 22:
                    return "accelerateInterpolator";
                case 23:
                    return "bounce";
                case 24:
                    return "bounceEaseIn";
                case 25:
                    return "bounceEaseOut";
                case 26:
                    return "bounceEaseInOut";
                default:
                    return "UNKNOWN";
            }
        }
        return "perlin";
    }

    static FolmeEase get(int style, double... params) {
        return EaseManager.getEasing(style, params);
    }
}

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

    static EaseManager.EaseStyle friction(float f) {
        return EaseManager.getStyle(-4, f);
    }

    static EaseManager.EaseStyle friction(FactorOperator factorOperator) {
        return EaseManager.getStyle(-4, factorOperator);
    }

    static EaseManager.EaseStyle accelerate(float f) {
        return EaseManager.getStyle(-3, f);
    }

    static EaseManager.EaseStyle accelerate(FactorOperator factorOperator) {
        return EaseManager.getStyle(-3, factorOperator);
    }

    static EaseManager.EaseStyle spring(float f, float f2) {
        return spring(f, f2, 1.0f);
    }

    static EaseManager.EaseStyle spring(float f, float f2, float f3) {
        return EaseManager.getStyle(-2, f, f2, f3);
    }

    static EaseManager.EaseStyle spring(FactorOperator factorOperator, FactorOperator factorOperator2, FactorOperator factorOperator3) {
        return EaseManager.getStyle(-2, factorOperator, factorOperator2, factorOperator3);
    }

    static EaseManager.EaseStyle springLegacy(float f, float f2, float f3) {
        return EaseManager.getStyle(0, f, f2, f3);
    }

    static EaseManager.EaseStyle springFunction(float f, float f2) {
        return EaseManager.getStyle(102, f, f2);
    }

    static EaseManager.EaseStyle bezier(long j, float f, float f2, float f3, float f4) {
        return EaseManager.getStyle(100, j, f, f2, f3, f4);
    }

    static EaseManager.EaseStyle bezier(float f, float f2, float f3, float f4, long j) {
        return EaseManager.getStyle(100, j, f, f2, f3, f4);
    }

    static EaseManager.EaseStyle linear(long j) {
        return EaseManager.getStyle(1, j);
    }

    static EaseManager.EaseStyle quadIn(long j) {
        return EaseManager.getStyle(2, j);
    }

    static EaseManager.EaseStyle quadOut(long j) {
        return EaseManager.getStyle(3, j);
    }

    static EaseManager.EaseStyle quadInOut(long j) {
        return EaseManager.getStyle(4, j);
    }

    static EaseManager.EaseStyle cubicIn(long j) {
        return EaseManager.getStyle(5, j);
    }

    static EaseManager.EaseStyle cubicOut(long j) {
        return EaseManager.getStyle(6, j);
    }

    static EaseManager.EaseStyle cubicInOut(long j) {
        return EaseManager.getStyle(7, j);
    }

    static EaseManager.EaseStyle quartIn(long j) {
        return EaseManager.getStyle(8, j);
    }

    static EaseManager.EaseStyle quartOut(long j) {
        return EaseManager.getStyle(9, j);
    }

    static EaseManager.EaseStyle quartInOut(long j) {
        return EaseManager.getStyle(10, j);
    }

    static EaseManager.EaseStyle quintIn(long j) {
        return EaseManager.getStyle(11, j);
    }

    static EaseManager.EaseStyle quintOut(long j) {
        return EaseManager.getStyle(12, j);
    }

    static EaseManager.EaseStyle quintInOut(long j) {
        return EaseManager.getStyle(13, j);
    }

    static EaseManager.EaseStyle sinIn(long j) {
        return sineIn(j);
    }

    static EaseManager.EaseStyle sineIn(long j) {
        return EaseManager.getStyle(14, j);
    }

    static EaseManager.EaseStyle sinOut(long j) {
        return sineOut(j);
    }

    static EaseManager.EaseStyle sineOut(long j) {
        return EaseManager.getStyle(15, j);
    }

    static EaseManager.EaseStyle sinInOut(long j) {
        return sineInOut(j);
    }

    static EaseManager.EaseStyle sineInOut(long j) {
        return EaseManager.getStyle(16, j);
    }

    static EaseManager.EaseStyle expoIn(long j) {
        return EaseManager.getStyle(17, j);
    }

    static EaseManager.EaseStyle expoOut(long j) {
        return EaseManager.getStyle(18, j);
    }

    static EaseManager.EaseStyle expoInOut(long j) {
        return EaseManager.getStyle(19, j);
    }

    static EaseManager.EaseStyle decelerate(float f, long j) {
        return EaseManager.getStyle(20, j, f);
    }

    static EaseManager.EaseStyle decelerate(long j) {
        return EaseManager.getStyle(20, j);
    }

    static EaseManager.EaseStyle accelerateDecelerate(long j) {
        return EaseManager.getStyle(21, j);
    }

    static EaseManager.EaseStyle accelerateInterpolator(float f, long j) {
        return EaseManager.getStyle(22, j, f);
    }

    static EaseManager.EaseStyle accelerateInterpolator(long j) {
        return EaseManager.getStyle(22, j);
    }

    static EaseManager.EaseStyle bounce(long j) {
        return EaseManager.getStyle(23, j);
    }

    static EaseManager.EaseStyle bounceEaseIn(long j) {
        return EaseManager.getStyle(24, j);
    }

    static EaseManager.EaseStyle bounceEaseOut(long j) {
        return EaseManager.getStyle(25, j);
    }

    static EaseManager.EaseStyle bounceEaseInOut(long j) {
        return EaseManager.getStyle(26, j);
    }

    static int getStyleDef(@NonNull String str) {
        if (str.equals("spring")) {
            return -2;
        }
        if (str.equals("springGravity")) {
            return 101;
        }
        if (str.equals("accelerate")) {
            return -3;
        }
        if (str.equals("friction")) {
            return -4;
        }
        if (str.equals("classicSpring")) {
            return 0;
        }
        if (str.equals("functionSpring")) {
            return 102;
        }
        if (str.equals("duration")) {
            return -1;
        }
        if (str.equals("linear")) {
            return 1;
        }
        if (str.equals("quadIn")) {
            return 2;
        }
        if (str.equals("quadOut")) {
            return 3;
        }
        if (str.equals("quadInOut")) {
            return 4;
        }
        if (str.equals("cubicIn")) {
            return 5;
        }
        if (str.equals("cubicOut")) {
            return 6;
        }
        if (str.equals("cubicInOut")) {
            return 7;
        }
        if (str.equals("quartIn")) {
            return 8;
        }
        if (str.equals("quartOut")) {
            return 9;
        }
        if (str.equals("quartInOut")) {
            return 10;
        }
        if (str.equals("quintIn")) {
            return 11;
        }
        if (str.equals("quintOut")) {
            return 12;
        }
        if (str.equals("quintInOut")) {
            return 13;
        }
        if (str.equals("sineIn")) {
            return 14;
        }
        if (str.equals("sineOut")) {
            return 15;
        }
        if (str.equals("sineInOut")) {
            return 16;
        }
        if (str.equals("expoIn")) {
            return 17;
        }
        if (str.equals("expoOut")) {
            return 18;
        }
        if (str.equals("expoInOut")) {
            return 19;
        }
        if (str.equals("decelerate")) {
            return 20;
        }
        if (str.equals("accelerateInterpolator")) {
            return 22;
        }
        if (str.equals("accelerateDecelerate")) {
            return 21;
        }
        if (str.equals("bounce")) {
            return 23;
        }
        if (str.equals("bounceEaseIn")) {
            return 24;
        }
        if (str.equals("bounceEaseOut")) {
            return 25;
        }
        return str.equals("bounceEaseInOut") ? 26 : 0;
    }

    static String getStyleName(int i) {
        if (i == 100) {
            return "bezier";
        }
        if (i == 102) {
            return "functionSpring";
        }
        if (i == 103) {
            return "damping";
        }
        if (i == 200) {
            return "perlin2";
        }
        if (i != 201) {
            switch (i) {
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

    static FolmeEase get(int i, double... dArr) {
        return EaseManager.getEasing(i, dArr);
    }
}

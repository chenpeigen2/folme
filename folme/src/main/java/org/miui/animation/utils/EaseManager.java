/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.utils;

import android.animation.TimeInterpolator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.miui.animation.FolmeEase;
import org.miui.animation.easing.AccelerateDecelerateEasing;
import org.miui.animation.easing.AndroidDampingEasing;
import org.miui.animation.easing.AndroidSpringEasing;
import org.miui.animation.easing.AndroidSpringGravityEasing;
import org.miui.animation.easing.BounceEasing;
import org.miui.animation.easing.BounceInEasing;
import org.miui.animation.easing.BounceInOutEasing;
import org.miui.animation.easing.BounceOutEasing;
import org.miui.animation.easing.CubicBezierEasing;
import org.miui.animation.easing.CubicInEasing;
import org.miui.animation.easing.CubicInOutEasing;
import org.miui.animation.easing.CubicOutEasing;
import org.miui.animation.easing.DecelerateEasing;
import org.miui.animation.easing.LinearEasing;
import org.miui.animation.easing.PerlinEasing;
import org.miui.animation.easing.QuadInEasing;
import org.miui.animation.easing.QuadInOutEasing;
import org.miui.animation.easing.QuadOutEasing;
import org.miui.animation.easing.QuartInEasing;
import org.miui.animation.easing.QuartInOutEasing;
import org.miui.animation.easing.QuartOutEasing;
import org.miui.animation.easing.SimpleEasing;
import org.miui.animation.easing.SineInEasing;
import org.miui.animation.easing.SineInOutEasing;
import org.miui.animation.easing.SineOutEasing;
import org.miui.animation.easing.SpringEasing;
import org.miui.animation.internal.DesignReview;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.MotionConverter;
import org.miui.animation.physics.FactorOperator;
import org.miui.animation.physics.PhysicsOperator;
import org.miui.animation.internal.FolmeCore;
import org.miui.view.animation.BounceEaseInInterpolator;
import org.miui.view.animation.BounceEaseInOutInterpolator;
import org.miui.view.animation.BounceEaseOutInterpolator;
import org.miui.view.animation.CubicEaseInInterpolator;
import org.miui.view.animation.CubicEaseInOutInterpolator;
import org.miui.view.animation.CubicEaseOutInterpolator;
import org.miui.view.animation.ExponentialEaseInInterpolator;
import org.miui.view.animation.ExponentialEaseInOutInterpolator;
import org.miui.view.animation.ExponentialEaseOutInterpolator;
import org.miui.view.animation.QuadraticEaseInInterpolator;
import org.miui.view.animation.QuadraticEaseInOutInterpolator;
import org.miui.view.animation.QuadraticEaseOutInterpolator;
import org.miui.view.animation.QuarticEaseInInterpolator;
import org.miui.view.animation.QuarticEaseInOutInterpolator;
import org.miui.view.animation.QuarticEaseOutInterpolator;
import org.miui.view.animation.QuinticEaseInInterpolator;
import org.miui.view.animation.QuinticEaseInOutInterpolator;
import org.miui.view.animation.QuinticEaseOutInterpolator;
import org.miui.view.animation.SineEaseInInterpolator;
import org.miui.view.animation.SineEaseInOutInterpolator;
import org.miui.view.animation.SineEaseOutInterpolator;

public class EaseManager {

    public static final long DEFAULT_DURATION = 300;

    public interface EaseStyleDef {
        // physics ease
        int REBOUND = -6; // factors: 0. rebound speed ratio (0 ~ 1), how much speed can be kept
        int STOP = -5;
        int FRICTION = -4; // factors: 0. friction factor (0 ~ 1);
        int ACCELERATE = -3; // factors: 0. accelerate (K pixels /s^2)
        int SPRING_PHY = -2; // factors: 0, damping; 1. response
        int DURATION = -1; // factors: 0, duration (ms)
        // duration ease or time ease
        int SPRING = 0; // factors: 0. duration; 1. damping; 2. response
        int LINEAR = 1;
        int QUAD_IN = 2;
        int QUAD_OUT = 3;
        int QUAD_INOUT = 4;
        int CUBIC_IN = 5;
        int CUBIC_OUT = 6;
        int CUBIC_INOUT = 7;
        int QUART_IN = 8;
        int QUART_OUT = 9;
        int QUART_INOUT = 10;
        int QUINT_IN = 11;
        int QUINT_OUT = 12;
        int QUINT_INOUT = 13;
        int SIN_IN = 14;
        int SINE_IN = 14;
        int SIN_OUT = 15;
        int SINE_OUT = 15;
        int SIN_INOUT = 16;
        int SINE_INOUT = 16;
        int EXPO_IN = 17;
        int EXPO_OUT = 18;
        int EXPO_INOUT = 19;
        int DECELERATE = 20;
        int ACCELERATE_DECELERATE = 21;
        int ACCELERATE_INTERPOLATOR = 22;
        int BOUNCE = 23;
        int BOUNCE_EASE_IN = 24;
        int BOUNCE_EASE_OUT = 25;
        int BOUNCE_EASE_INOUT = 26;
        int BEZIER = 100;
        int SPRING_GRAVITY = 101; // factors: 0. damping; 1. response; 2. gravity
        int SPRING_FUNCTION = 102; // factors: 0. damping; 1. response
        int DAMPING = 103; // factors: 0. damping; 1. gravity

        int PERLIN2 = 200;
        int PERLIN = 201;
    }

    static final ConcurrentHashMap<Integer, TimeInterpolator> sInterpolatorCache = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<Integer, Motion> sDurationMotionCache = new ConcurrentHashMap<>();

    public static class EaseStyle implements DesignReview {
        public final int style;
        public volatile double[] factors;
        public @Nullable double[] parameters;
        public boolean stopAtTarget;

        @Deprecated
        public EaseStyle(int s, float... fa) {
            style = s;
            factors = new double[fa.length];
            for (int i = 0; i < fa.length; i++) {
                factors[i] = fa[i];
            }
            parameters = new double[] { 0, 0 };
            setParameters(this, parameters);
        }

        public EaseStyle(int s, double... fa) {
            style = s;
            factors = fa;
            parameters = new double[] { 0, 0 };
            setParameters(this, parameters);
        }

        public EaseStyle(int s, FactorOperator... faOperators) {
            style = s;
            factors = new double[faOperators.length];
            for (int i = 0; i < faOperators.length; i++) {
                factors[i] = faOperators[i].getFactor();
            }
            parameters = new double[] { 0, 0 };
            setParameters(this, parameters);
        }

        public void setFactors(FactorOperator... faOperators) {
            factors = new double[faOperators.length];
            for (int i = 0; i < faOperators.length; i++) {
                factors[i] = faOperators[i].getFactor();
            }
        }

        public void setFactors(double... fa) {
            factors = fa;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof EaseStyle)) {
                return false;
            }
            final EaseStyle easeStyle = (EaseStyle) o;
            return style == easeStyle.style &&
                    Arrays.equals(factors, easeStyle.factors);
        }

        @Override
        public int hashCode() {
            int result = Objects.hash(style);
            result = 31 * result + Arrays.hashCode(factors);
            return result;
        }

        @Override
        public String toString() {
            return "Ease{" +
                    "style=" + style +
                    ", factors=" + Arrays.toString(factors) +
                    '}';
        }

        @Override
        public String getDesignInfo() {
            StringBuilder b = new StringBuilder();
            b.append('[');
            b.append("\"").append(FolmeEase.getStyleName(style)).append("\", ");
            for (int i = 0; i < factors.length; i++) {
                b.append(factors[i]);
                if (i == factors.length - 1)
                    break;
                b.append(", ");
            }
            b.append(']');
            return b.toString();
        }

        private static void setParameters(EaseManager.EaseStyle ease, double[] params) {
            PhysicsOperator operator = ease == null ? null : FolmeCore.getPhyOperator(ease.style);
            if (operator != null) {
                operator.getParameters(ease.factors, params);
            } else {
                Arrays.fill(params, 0);
            }
        }
    }

    public static class StepPhysicsEaseStyle extends EaseStyle {

        public StepPhysicsEaseStyle(int s, double... fa) {
            super(s, fa);
            parameters = new double[] { 0, 0 };
            setParameters(this, parameters);
        }

        public StepPhysicsEaseStyle(int s, FactorOperator... faOperators) {
            super(s, faOperators);
            parameters = new double[] { 0, 0 };
            setParameters(this, parameters);
        }

        public void setFactors(FactorOperator... faOperators) {
            factors = new double[faOperators.length];
            for (int i = 0; i < faOperators.length; i++) {
                factors[i] = faOperators[i].getFactor();
            }
            setParameters(this, parameters);
        }

        public void setFactors(double... fa) {
            factors = fa;
            setParameters(this, parameters);
        }

        @Override
        public int hashCode() {
            int result = Objects.hash(style);
            result = 31 * result + Arrays.hashCode(factors);
            return result;
        }

        @Override
        public String toString() {
            return "StepPhyEase{" +
                    "style=" + style +
                    ", factors=" + Arrays.toString(factors) +
                    ", parameters = " + Arrays.toString(parameters) +
                    '}';
        }

        private static void setParameters(EaseManager.EaseStyle ease, double[] params) {
            PhysicsOperator operator = ease == null ? null : FolmeCore.getPhyOperator(ease.style);
            if (operator != null) {
                operator.getParameters(ease.factors, params);
            } else {
                Arrays.fill(params, 0);
            }
        }
    }

    public static class PhysicsMotionEaseStyle extends EaseStyle {

        public Motion motion;

        public PhysicsMotionEaseStyle(int s, double... factors) {
            super(s, factors);
            FolmeEase ease = FolmeEase.get(s, factors);
            if (ease instanceof SpringEasing) {
                motion = null;
            } else {
                motion = ease.newMotion();
            }
        }

        @Override
        public String toString() {
            return "PhyMotion{" +
                    "style=" + style +
                    ", factors=" + Arrays.toString(factors) +
                    '}';
        }
    }

    public static class DurationMotionEaseStyle extends EaseStyle {

        public DurationMotionEaseStyle(int s, double... factors) {
            super(s, factors);
        }

        @Override
        public String toString() {
            return "DurationMotion{" +
                    "style=" + style +
                    ", duration=" + factors[0] +
                    ", factors=" + Arrays.toString(factors) +
                    '}';
        }

    }

    @Deprecated
    public static class InterpolateEaseStyle extends EaseStyle {

        public long duration = DEFAULT_DURATION; // 300

        @Deprecated
        public InterpolateEaseStyle(int s) {
            super(s, 0.0);
            parameters = null;
        }

        @Deprecated
        public InterpolateEaseStyle(int s, float... factors) {
            super(s, factors);
            parameters = null;
        }

        @Deprecated
        public InterpolateEaseStyle(int s, double... factors) {
            super(s, factors);
            parameters = null;
        }

        public InterpolateEaseStyle setDuration(long d) {
            duration = d;
            return this;
        }

        @Override
        public String toString() {
            return "Interpolate{" +
                    "style=" + style +
                    ", duration=" + duration +
                    ", factors=" + Arrays.toString(factors) +
                    '}';
        }
    }

    public static boolean isPhysicsStyle(int styleDef) {
        return styleDef <= EaseStyleDef.SPRING_PHY;
    }

    public static boolean isDurationMotionStyle(int styleDef) {
        return styleDef == EaseStyleDef.DURATION || (styleDef > EaseStyleDef.SPRING && styleDef <= EaseStyleDef.BEZIER);
    }

    public static boolean isPhysicsMotionStyle(int styleDef) {
        return styleDef > EaseStyleDef.BEZIER;
    }

    @Deprecated
    public static EaseStyle getStyle(int styleDef) {
        return getStyle(styleDef, 300.0);
    }

    public static EaseStyle getStyle(int styleDef, FactorOperator... faOperators) {
        double[] factors = new double[faOperators.length];
        for (int i = 0; i < faOperators.length; i++) {
            factors[i] = faOperators[i].getFactor();
        }
        return getStyle(styleDef, factors);
    }

    public static EaseStyle getStyle(int styleDef, float... values) {
        double[] factors = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            factors[i] = values[i];
        }
        return getStyle(styleDef, factors);
    }

    public static EaseStyle getStyle(int styleDef, double... values) {
        if (styleDef == EaseStyleDef.ACCELERATE_INTERPOLATOR || styleDef == EaseStyleDef.SPRING) {
            double[] factors = values.length > 1
                    ? Arrays.copyOfRange(values, 1, values.length) : new double[0];
            InterpolateEaseStyle style = new InterpolateEaseStyle(styleDef, factors);
            if (values.length > 0) {
                style.setDuration((int) values[0]);
            }
            return style;
        } else if (isDurationMotionStyle(styleDef)) {
            return new DurationMotionEaseStyle(styleDef, values);
        } else if (isPhysicsMotionStyle(styleDef)) {
            return new PhysicsMotionEaseStyle(styleDef, values);
        }
        return new StepPhysicsEaseStyle(styleDef, values);
    }

    @Deprecated
    public static TimeInterpolator getInterpolator(int styleDef, float... values) {
        double[] doubles = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            doubles[i] = values[i];
        }
        return getInterpolator(styleDef, doubles);
    }

    public static TimeInterpolator getInterpolator(int styleDef, double... values) {
        InterpolateEaseStyle style = getInterpolatorStyle(styleDef, values);
        return getInterpolator(style);
    }

    private static InterpolateEaseStyle getInterpolatorStyle(int styleDef, double... values) {
        return new InterpolateEaseStyle(styleDef, values);
    }

    public static TimeInterpolator getInterpolator(InterpolateEaseStyle easeStyle) {
        if (easeStyle != null) {
            TimeInterpolator interpolator = sInterpolatorCache.get(easeStyle.style);
            if (interpolator == null) {
                interpolator = createTimeInterpolator(easeStyle.style, easeStyle.factors);
                if (interpolator != null) {
                    sInterpolatorCache.put(easeStyle.style, interpolator);
                }
            }
            return interpolator;
        }
        return null;
    }

    @Deprecated
    static TimeInterpolator createTimeInterpolator(int style, double... factors) {
        switch (style) {
            case EaseStyleDef.SPRING:
                return new SpringInterpolator()
                        .setDamping((float) factors[0])
                        .setResponse((float) factors[1]);
            case EaseStyleDef.LINEAR:
                return new LinearInterpolator();
            case EaseStyleDef.QUAD_IN:
                return new QuadraticEaseInInterpolator();
            case EaseStyleDef.QUAD_OUT:
                return new QuadraticEaseOutInterpolator();
            case EaseStyleDef.QUAD_INOUT:
                return new QuadraticEaseInOutInterpolator();
            case EaseStyleDef.CUBIC_IN:
                return new CubicEaseInInterpolator();
            case EaseStyleDef.CUBIC_OUT:
                return new CubicEaseOutInterpolator();
            case EaseStyleDef.CUBIC_INOUT:
                return new CubicEaseInOutInterpolator();
            case EaseStyleDef.QUART_IN:
                return new QuarticEaseInInterpolator();
            case EaseStyleDef.QUART_OUT:
                return new QuarticEaseOutInterpolator();
            case EaseStyleDef.QUART_INOUT:
                return new QuarticEaseInOutInterpolator();
            case EaseStyleDef.QUINT_IN:
                return new QuinticEaseInInterpolator();
            case EaseStyleDef.QUINT_OUT:
                return new QuinticEaseOutInterpolator();
            case EaseStyleDef.QUINT_INOUT:
                return new QuinticEaseInOutInterpolator();
            case EaseStyleDef.SIN_IN:
                return new SineEaseInInterpolator();
            case EaseStyleDef.SIN_OUT:
                return new SineEaseOutInterpolator();
            case EaseStyleDef.SIN_INOUT:
                return new SineEaseInOutInterpolator();
            case EaseStyleDef.EXPO_IN:
                return new ExponentialEaseInInterpolator();
            case EaseStyleDef.EXPO_OUT:
                return new ExponentialEaseOutInterpolator();
            case EaseStyleDef.EXPO_INOUT:
                return new ExponentialEaseInOutInterpolator();
            case EaseStyleDef.DECELERATE:
                return new DecelerateInterpolator();
            case EaseStyleDef.ACCELERATE_INTERPOLATOR:
                return new AccelerateInterpolator();
            case EaseStyleDef.ACCELERATE_DECELERATE:
                return new AccelerateDecelerateInterpolator();
            case EaseStyleDef.BOUNCE:
                return new BounceInterpolator();
            case EaseStyleDef.BOUNCE_EASE_IN:
                return new BounceEaseInInterpolator();
            case EaseStyleDef.BOUNCE_EASE_OUT:
                return new BounceEaseOutInterpolator();
            case EaseStyleDef.BOUNCE_EASE_INOUT:
                return new BounceEaseInOutInterpolator();
            default:
                return null;
        }
    }

    public static Motion getDurationMotion(DurationMotionEaseStyle easeStyle) {
        if (easeStyle.style == EaseStyleDef.BEZIER) {
            return createDurationMotionNoCache(easeStyle);
        }
        if (easeStyle != null) {
            Motion motion = sDurationMotionCache.get(easeStyle.style);
            if (motion == null) {
                motion = createDurationMotion(easeStyle.style);
                if (motion != null) {
                    sDurationMotionCache.put(easeStyle.style, motion);
                }
            }
            return motion;
        }
        return null;
    }

    private static Motion createDurationMotionNoCache(DurationMotionEaseStyle easeStyle) {
        double[] factors = Arrays.copyOf(easeStyle.factors, easeStyle.factors.length);
        // Duration类型的Ease曲线，时间参数全部归一化处理，会在FolmeCore updateDurationMotionAnim中通过scale的方式匹配设置的动画时间
        factors[0] = 1.0;
        FolmeEase easing = getEasing(easeStyle.style, factors);
        Motion motion;
        if (easing instanceof SimpleEasing) {
            double scale = 1.0;
            motion = new MotionConverter(easing.newMotion(), 0.0, scale);
            motion.setInitialV(((SimpleEasing) easing).startSpeed() * scale);
        } else {
            motion = easing.newMotion();
        }
        return motion;
    }

    private static Motion createDurationMotion(int styleDef) {
        FolmeEase easing = getEasing(styleDef, 1.0);
        Motion motion;
        if (easing instanceof SimpleEasing) {
            double scale = 1.0;
            motion = new MotionConverter(easing.newMotion(), 0.0, scale);
            motion.setInitialV(((SimpleEasing) easing).startSpeed() * scale);
        } else {
            motion = easing.newMotion();
        }
        return motion;
    }

    public static FolmeEase getEasing(int style, double... params) {
        switch (style) {
            case EaseStyleDef.BEZIER:
                ensureParamsLength(params, 5, FolmeEase.BEZIER);
                return new CubicBezierEasing(params[0], params[1], params[2], params[3], params[4]);
            case EaseStyleDef.SPRING_FUNCTION:
                ensureParamsLength(params, 2, FolmeEase.SPRING_FUNCTION);
                return new AndroidSpringEasing(params[0], params[1]);
            case EaseStyleDef.DAMPING:
                ensureParamsLength(params, 2, FolmeEase.DAMPING);
                return new AndroidDampingEasing(params[0], params[1]);
            case EaseStyleDef.PERLIN:
                ensureParamsLength(params, 2, FolmeEase.PERLIN);
                return new PerlinEasing(params[0], params[1], PerlinEasing.INTERPOLATOR);
            case EaseStyleDef.PERLIN2:
                ensureParamsLength(params, 2, FolmeEase.PERLIN2);
                return new PerlinEasing(params[0], params[1], PerlinEasing.INTERPOLATOR2);
            case EaseStyleDef.SPRING_GRAVITY:
                ensureParamsLength(params, 3, FolmeEase.SPRING_GRAVITY);
                return new AndroidSpringGravityEasing(params[0], params[1], params[2]);
            case EaseStyleDef.DURATION:
            case EaseStyleDef.LINEAR:
                ensureParamsLength(params, 1, FolmeEase.LINEAR);
                return new LinearEasing(params[0]);
            case EaseStyleDef.QUAD_IN:
                ensureParamsLength(params, 1, FolmeEase.QUAD_IN);
                return new QuadInEasing(params[0]);
            case EaseStyleDef.QUAD_OUT:
                ensureParamsLength(params, 1, FolmeEase.QUAD_OUT);
                return new QuadOutEasing(params[0]);
            case EaseStyleDef.QUAD_INOUT:
                ensureParamsLength(params, 1, FolmeEase.QUAD_INOUT);
                return new QuadInOutEasing(params[0]);
            case EaseStyleDef.CUBIC_IN:
                ensureParamsLength(params, 1, FolmeEase.CUBIC_IN);
                return new CubicInEasing(params[0]);
            case EaseStyleDef.CUBIC_OUT:
                ensureParamsLength(params, 1, FolmeEase.CUBIC_OUT);
                return new CubicOutEasing(params[0]);
            case EaseStyleDef.CUBIC_INOUT:
                ensureParamsLength(params, 1, FolmeEase.CUBIC_INOUT);
                return new CubicInOutEasing(params[0]);
            case EaseStyleDef.QUART_IN:
                ensureParamsLength(params, 1, FolmeEase.QUAD_IN);
                return new QuartInEasing(params[0]);
            case EaseStyleDef.QUART_OUT:
                ensureParamsLength(params, 1, FolmeEase.QUART_OUT);
                return new QuartOutEasing(params[0]);
            case EaseStyleDef.QUART_INOUT:
                ensureParamsLength(params, 1, FolmeEase.QUART_INOUT);
                return new QuartInOutEasing(params[0]);
            case EaseStyleDef.QUINT_IN:
                ensureParamsLength(params, 1, FolmeEase.QUINT_IN);
                return new CubicBezierEasing(params[0], 0.64, 0, 0.78, 0);
            case EaseStyleDef.QUINT_OUT:
                ensureParamsLength(params, 1, FolmeEase.QUINT_OUT);
                return new CubicBezierEasing(params[0], 0.22, 1, 0.36, 1);
            case EaseStyleDef.QUINT_INOUT:
                ensureParamsLength(params, 1, FolmeEase.QUINT_INOUT);
                return new CubicBezierEasing(params[0], 0.83, 0, 0.17, 1);
            case EaseStyleDef.SINE_IN:
                ensureParamsLength(params, 1, FolmeEase.SINE_IN);
                return new SineInEasing(params[0]);
            case EaseStyleDef.SINE_OUT:
                ensureParamsLength(params, 1, FolmeEase.SINE_OUT);
                return new SineOutEasing(params[0]);
            case EaseStyleDef.SINE_INOUT:
                ensureParamsLength(params, 1, FolmeEase.SINE_INOUT);
                return new SineInOutEasing(params[0]);
            case EaseStyleDef.EXPO_IN:
                ensureParamsLength(params, 1, FolmeEase.EXPO_IN);
                return new CubicBezierEasing(params[0], 0.7, 0, 0.84, 0);
            case EaseStyleDef.EXPO_OUT:
                ensureParamsLength(params, 1, FolmeEase.EXPO_OUT);
                return new CubicBezierEasing(params[0], 0.16, 1, 0.3, 1);
            case EaseStyleDef.EXPO_INOUT:
                ensureParamsLength(params, 1, FolmeEase.EXPO_INOUT);
                return new CubicBezierEasing(params[0], 0.87, 0, 0.13, 1);
            case EaseStyleDef.DECELERATE:
                ensureParamsLength(params, 1, FolmeEase.DECELERATE);
                return new DecelerateEasing(params[0]);
            case EaseStyleDef.ACCELERATE_DECELERATE:
                ensureParamsLength(params, 1, FolmeEase.ACCELERATE_DECELERATE);
                return new AccelerateDecelerateEasing(params[0]);
            case EaseStyleDef.BOUNCE:
                ensureParamsLength(params, 1, FolmeEase.BOUNCE);
                return new BounceEasing(params[0]);
            case EaseStyleDef.BOUNCE_EASE_IN:
                ensureParamsLength(params, 1, FolmeEase.BOUNCE_EASE_IN);
                return new BounceInEasing(params[0]);
            case EaseStyleDef.BOUNCE_EASE_OUT:
                ensureParamsLength(params, 1, FolmeEase.BOUNCE_EASE_OUT);
                return new BounceOutEasing(params[0]);
            case EaseStyleDef.BOUNCE_EASE_INOUT:
                ensureParamsLength(params, 1, FolmeEase.BOUNCE_EASE_INOUT);
                return new BounceInOutEasing(params[0]);
            default:
                throw new IllegalArgumentException("unknown style: " + style);
        }
    }

    private static void ensureParamsLength(double[] params, int length, String name) {
        if (params.length != length) {
            throw new IllegalArgumentException(name + " must provide " + length + " param(s)");
        }
    }

    /**
     * @deprecated
     * @hide
     */
    public static class SpringInterpolator implements TimeInterpolator {

        private float damping = 0.95f;
        private float response = 0.6f;
        private float initial = -1.0f;

        private float c1= initial;
        private float m = 1.0f;

        private float k, c, w, r, c2;
        private long duration = 1000; // compatibility; risky to modify online easing

        public SpringInterpolator() {
            updateParameters();
        }

        @Override
        public float getInterpolation(float input) {
            float t = input / 1000 * duration;
            return (float) (
                    Math.pow(Math.E, r * t) * (c1 * Math.cos(w * t) + c2 * Math.sin(w * t)) + 1.0f);
        }

        public float getDamping() {
            return damping;
        }

        public float getResponse() {
            return response;
        }

        public SpringInterpolator setDamping(float damping) {
            this.damping = damping;
            updateParameters();
            return this;
        }

        public SpringInterpolator setResponse(float response) {
            this.response = response;
            updateParameters();
            return this;
        }

        public SpringInterpolator setDuration(long duration) {
            this.duration = duration;
            return this;
        }

        private void updateParameters() {
            double zeta = damping;
            double omega = 2.0 * Math.PI / response;
            // k is stiffness
            // 1. omega = sqrt(k / mass)
            // 2. k = omega^2 * mass
            k = (float) (omega * omega * m);
            // c is damp
            // 1. zeta = c / (2 * sqrt(k * mass))
            // 2. c = zeta * 2 * sqrt(k * mass)
            // change k to omega * omega * mass
            // 3. c = zeta * 2 * sqrt(omega * omega * mass * mass)
            // 4. c = 2 * zeta * omega * mass
            c = (float) (2 * zeta * omega * m);
            double p = c / m;
            double q = k / m;
            double delta = p * p - 4.0f * q;
            // alpha, 衰减系数
            // 1. alpha = omega * zeta
            // 2. alpha = c / (2 * m); p = 2 / m
            // 3. alpha = p / 2; 因为实际使用时采用的是 - alpha * time，这里直接将 alpha 加上负号
            r = (float) -(p / 2.0);
            // omega_d, 带阻尼频率(衰减频率)
            w = (float) Math.sqrt(-delta) / 2.0f; // beta
            c2= (0 - r * initial) / w;
        }
    }
}

package org.miui.animation.utils;

import android.animation.TimeInterpolator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.miui.animation.FolmeEase;
import org.miui.animation.easing.AccelerateDecelerateEasing;
import org.miui.animation.easing.AccelerateEasing;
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
import org.miui.animation.internal.FolmeCore;
import org.miui.animation.motion.AndroidMotion;
import org.miui.animation.motion.Motion;
import org.miui.animation.motion.MotionConverter;
import org.miui.animation.physics.FactorOperator;
import org.miui.animation.physics.PhysicsOperator;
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

/* loaded from: classes2.dex */
public class EaseManager {
    public static final long DEFAULT_DURATION = 300;
    static final ConcurrentHashMap<Integer, TimeInterpolator> sInterpolatorCache = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<Integer, Motion> sDurationMotionCache = new ConcurrentHashMap<>();

    public interface EaseStyleDef {
        public static final int ACCELERATE = -3;
        public static final int ACCELERATE_DECELERATE = 21;
        public static final int ACCELERATE_INTERPOLATOR = 22;
        public static final int BEZIER = 100;
        public static final int BOUNCE = 23;
        public static final int BOUNCE_EASE_IN = 24;
        public static final int BOUNCE_EASE_INOUT = 26;
        public static final int BOUNCE_EASE_OUT = 25;
        public static final int CUBIC_IN = 5;
        public static final int CUBIC_INOUT = 7;
        public static final int CUBIC_OUT = 6;
        public static final int DAMPING = 103;
        public static final int DECELERATE = 20;
        public static final int DURATION = -1;
        public static final int EXPO_IN = 17;
        public static final int EXPO_INOUT = 19;
        public static final int EXPO_OUT = 18;
        public static final int FRICTION = -4;
        public static final int LINEAR = 1;
        public static final int PERLIN = 201;
        public static final int PERLIN2 = 200;
        public static final int QUAD_IN = 2;
        public static final int QUAD_INOUT = 4;
        public static final int QUAD_OUT = 3;
        public static final int QUART_IN = 8;
        public static final int QUART_INOUT = 10;
        public static final int QUART_OUT = 9;
        public static final int QUINT_IN = 11;
        public static final int QUINT_INOUT = 13;
        public static final int QUINT_OUT = 12;
        public static final int REBOUND = -6;
        public static final int SINE_IN = 14;
        public static final int SINE_INOUT = 16;
        public static final int SINE_OUT = 15;
        public static final int SIN_IN = 14;
        public static final int SIN_INOUT = 16;
        public static final int SIN_OUT = 15;
        public static final int SPRING = 0;
        public static final int SPRING_FUNCTION = 102;
        public static final int SPRING_GRAVITY = 101;
        public static final int SPRING_PHY = -2;
        public static final int STOP = -5;
    }

    public static boolean isDurationMotionStyle(int styleDef) {
        if (styleDef != -1) {
            return styleDef > 0 && styleDef <= 100;
        }
        return true;
    }

    public static boolean isPhysicsMotionStyle(int styleDef) {
        return styleDef > 100;
    }

    public static boolean isPhysicsStyle(int styleDef) {
        return styleDef <= -2;
    }

    public static class EaseStyle implements DesignReview {
        public volatile double[] factors;

        @Nullable
        public double[] parameters;
        public boolean stopAtTarget;
        public final int style;

        @Deprecated
        public EaseStyle(int s, float... fa) {
            this.style = s;
            if (fa != null && fa.length > 0) {
                this.factors = new double[fa.length];
                for (int i2 = 0; i2 < fa.length; i2++) {
                    this.factors[i2] = fa[i2];
                }
            } else {
                this.factors = new double[]{300.0d};
            }
            double[] dArr = {0.0d, 0.0d, 0.0d};
            this.parameters = dArr;
            setParameters(this, dArr);
        }

        public EaseStyle(int s, double... fa) {
            this.style = s;
            if (fa != null && fa.length > 0) {
                this.factors = new double[fa.length];
                for (int i2 = 0; i2 < fa.length; i2++) {
                    this.factors[i2] = fa[i2];
                }
            } else {
                this.factors = new double[]{300.0d};
            }
            double[] dArr2 = {0.0d, 0.0d, 0.0d};
            this.parameters = dArr2;
            setParameters(this, dArr2);
        }

        public EaseStyle(int s, FactorOperator... factorOperatorArr) {
            this.style = s;
            this.factors = new double[factorOperatorArr.length];
            for (int i2 = 0; i2 < factorOperatorArr.length; i2++) {
                this.factors[i2] = factorOperatorArr[i2].getFactor();
            }
            double[] dArr = {0.0d, 0.0d};
            this.parameters = dArr;
            setParameters(this, dArr);
        }

        public void setFactors(FactorOperator... factorOperatorArr) {
            this.factors = new double[factorOperatorArr.length];
            for (int i = 0; i < factorOperatorArr.length; i++) {
                this.factors[i] = factorOperatorArr[i].getFactor();
            }
        }

        public void setFactors(double... fa) {
            this.factors = fa;
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof EaseStyle)) {
                return false;
            }
            EaseStyle easeStyle = (EaseStyle) o;
            return this.style == easeStyle.style && Arrays.equals(this.factors, easeStyle.factors);
        }

        public int hashCode() {
            return (Objects.hash(Integer.valueOf(this.style)) * 31) + Arrays.hashCode(this.factors);
        }

        public String toString() {
            return "Ease{style=" + this.style + ", factors=" + Arrays.toString(this.factors) + '}';
        }

        @Override // org.miui.animation.internal.DesignReview
        public String getDesignInfo() {
            StringBuilder sb = new StringBuilder();
            sb.append('[');
            sb.append("\"");
            sb.append(FolmeEase.getStyleName(this.style));
            sb.append("\", ");
            for (int i = 0; i < this.factors.length; i++) {
                sb.append(this.factors[i]);
                if (i == this.factors.length - 1) {
                    break;
                }
                sb.append(", ");
            }
            sb.append(']');
            return sb.toString();
        }

        private static void setParameters(EaseStyle easeStyle, double[] dArr) {
            PhysicsOperator phyOperator = easeStyle == null ? null : FolmeCore.getPhyOperator(easeStyle.style);
            if (phyOperator != null) {
                phyOperator.getParameters(easeStyle.factors, dArr);
            } else {
                Arrays.fill(dArr, 0.0d);
            }
        }
    }

    public static class StepPhysicsEaseStyle extends EaseStyle {
        public StepPhysicsEaseStyle(int s, double... fa) {
            super(s, fa);
        }

        public StepPhysicsEaseStyle(int s, FactorOperator... factorOperatorArr) {
            super(s, factorOperatorArr);
        }

        @Override // org.miui.animation.utils.EaseManager.EaseStyle
        public void setFactors(FactorOperator... factorOperatorArr) {
            this.factors = new double[factorOperatorArr.length];
            for (int i = 0; i < factorOperatorArr.length; i++) {
                this.factors[i] = factorOperatorArr[i].getFactor();
            }
            setParameters(this, this.parameters);
        }

        @Override // org.miui.animation.utils.EaseManager.EaseStyle
        public void setFactors(double... fa) {
            this.factors = fa;
            setParameters(this, this.parameters);
        }

        @Override // org.miui.animation.utils.EaseManager.EaseStyle
        public int hashCode() {
            return (Objects.hash(Integer.valueOf(this.style)) * 31) + Arrays.hashCode(this.factors);
        }

        @Override // org.miui.animation.utils.EaseManager.EaseStyle
        public String toString() {
            return "StepPhyEase{style=" + this.style + ", factors=" + Arrays.toString(this.factors) + ", parameters = " + Arrays.toString(this.parameters) + '}';
        }

        private static void setParameters(EaseStyle easeStyle, double[] dArr) {
            PhysicsOperator phyOperator = easeStyle == null ? null : FolmeCore.getPhyOperator(easeStyle.style);
            if (phyOperator != null) {
                phyOperator.getParameters(easeStyle.factors, dArr);
            } else {
                Arrays.fill(dArr, 0.0d);
            }
        }
    }

    public static class PhysicsMotionEaseStyle extends EaseStyle {
        public Motion motion;

        public PhysicsMotionEaseStyle(int s, double... factors) {
            super(s, factors);
            FolmeEase folmeEase = FolmeEase.get(s, factors);
            if (folmeEase instanceof SpringEasing) {
                Motion motionNewMotion = ((SpringEasing) FolmeEase.get(this.style, factors)).newMotion(1.0d);
                this.motion = motionNewMotion;
                ((AndroidMotion) motionNewMotion).setThreshold(9.999999974752427E-7d);
                return;
            }
            this.motion = folmeEase.newMotion();
        }

        @Override // org.miui.animation.utils.EaseManager.EaseStyle
        public String toString() {
            return "PhyMotion{style=" + this.style + ", factors=" + Arrays.toString(this.factors) + '}';
        }
    }

    public static class DurationMotionEaseStyle extends EaseStyle {
        public DurationMotionEaseStyle(int s, double... factors) {
            super(s, factors);
        }

        @Override // org.miui.animation.utils.EaseManager.EaseStyle
        public void setFactors(double... fa) {
            if (fa == null || fa.length == 0) {
                this.factors = new double[]{300.0d};
            } else {
                this.factors = fa;
            }
        }

        @Override // org.miui.animation.utils.EaseManager.EaseStyle
        public String toString() {
            return "DurationMotion{style=" + this.style + ", duration=" + this.factors[0] + ", factors=" + Arrays.toString(this.factors) + '}';
        }
    }

    @Deprecated
    public static class InterpolateEaseStyle extends EaseStyle {
        public long duration;

        @Deprecated
        public InterpolateEaseStyle(int s) {
            super(s, 0.0d);
            this.duration = 300L;
            this.parameters = null;
        }

        @Deprecated
        public InterpolateEaseStyle(int s, float... factors) {
            super(s, factors);
            this.duration = 300L;
            this.parameters = null;
        }

        @Deprecated
        public InterpolateEaseStyle(int s, double... factors) {
            super(s, factors);
            this.duration = 300L;
            this.parameters = null;
        }

        public InterpolateEaseStyle setDuration(long d) {
            this.duration = d;
            return this;
        }

        @Override // org.miui.animation.utils.EaseManager.EaseStyle
        public String toString() {
            return "Interpolate{style=" + this.style + ", duration=" + this.duration + ", factors=" + Arrays.toString(this.factors) + '}';
        }
    }

    @NonNull
    @Deprecated
    public static EaseStyle getStyle(int styleDef) {
        return getStyle(styleDef, 300.0d);
    }

    @NonNull
    public static EaseStyle getStyle(int styleDef, FactorOperator... factorOperatorArr) {
        double[] dArr = new double[factorOperatorArr.length];
        for (int i2 = 0; i2 < factorOperatorArr.length; i2++) {
            dArr[i2] = factorOperatorArr[i2].getFactor();
        }
        return getStyle(styleDef, dArr);
    }

    @NonNull
    public static EaseStyle getStyle(int styleDef, float... values) {
        double[] dArr = new double[values.length];
        for (int i2 = 0; i2 < values.length; i2++) {
            dArr[i2] = values[i2];
        }
        return getStyle(styleDef, dArr);
    }

    @NonNull
    public static EaseStyle getStyle(int styleDef, double... values) {
        if (styleDef == 0) {
            InterpolateEaseStyle interpolateEaseStyle = new InterpolateEaseStyle(styleDef, values.length > 1 ? Arrays.copyOfRange(values, 1, values.length) : new double[0]);
            if (values.length > 0) {
                interpolateEaseStyle.setDuration((int) values[0]);
            }
            return interpolateEaseStyle;
        }
        if (isDurationMotionStyle(styleDef)) {
            return new DurationMotionEaseStyle(styleDef, values);
        }
        if (isPhysicsMotionStyle(styleDef)) {
            return new PhysicsMotionEaseStyle(styleDef, values);
        }
        return new StepPhysicsEaseStyle(styleDef, values);
    }

    @Deprecated
    public static TimeInterpolator getInterpolator(int styleDef, float... values) {
        double[] dArr = new double[values.length];
        for (int i2 = 0; i2 < values.length; i2++) {
            dArr[i2] = values[i2];
        }
        return getInterpolator(styleDef, dArr);
    }

    public static TimeInterpolator getInterpolator(int styleDef, double... values) {
        return getInterpolator(getInterpolatorStyle(styleDef, values));
    }

    private static InterpolateEaseStyle getInterpolatorStyle(int styleDef, double... values) {
        return new InterpolateEaseStyle(styleDef, values);
    }

    @Nullable
    public static TimeInterpolator getInterpolator(InterpolateEaseStyle interpolateEaseStyle) {
        if (interpolateEaseStyle == null) {
            return null;
        }
        ConcurrentHashMap<Integer, TimeInterpolator> concurrentHashMap = sInterpolatorCache;
        TimeInterpolator timeInterpolatorCreateTimeInterpolator = concurrentHashMap.get(Integer.valueOf(interpolateEaseStyle.style));
        if (timeInterpolatorCreateTimeInterpolator == null && (timeInterpolatorCreateTimeInterpolator = createTimeInterpolator(interpolateEaseStyle.style, interpolateEaseStyle.factors)) != null) {
            concurrentHashMap.put(Integer.valueOf(interpolateEaseStyle.style), timeInterpolatorCreateTimeInterpolator);
        }
        return timeInterpolatorCreateTimeInterpolator;
    }

    @Deprecated
    public static TimeInterpolator createTimeInterpolator(int style, double... factors) {
        switch (style) {
            case 0:
                return new SpringInterpolator().setDamping((float) factors[0]).setResponse((float) factors[1]);
            case 1:
                return new LinearInterpolator();
            case 2:
                return new QuadraticEaseInInterpolator();
            case 3:
                return new QuadraticEaseOutInterpolator();
            case 4:
                return new QuadraticEaseInOutInterpolator();
            case 5:
                return new CubicEaseInInterpolator();
            case 6:
                return new CubicEaseOutInterpolator();
            case 7:
                return new CubicEaseInOutInterpolator();
            case 8:
                return new QuarticEaseInInterpolator();
            case 9:
                return new QuarticEaseOutInterpolator();
            case 10:
                return new QuarticEaseInOutInterpolator();
            case 11:
                return new QuinticEaseInInterpolator();
            case 12:
                return new QuinticEaseOutInterpolator();
            case 13:
                return new QuinticEaseInOutInterpolator();
            case 14:
                return new SineEaseInInterpolator();
            case 15:
                return new SineEaseOutInterpolator();
            case 16:
                return new SineEaseInOutInterpolator();
            case 17:
                return new ExponentialEaseInInterpolator();
            case 18:
                return new ExponentialEaseOutInterpolator();
            case 19:
                return new ExponentialEaseInOutInterpolator();
            case 20:
                return new DecelerateInterpolator();
            case 21:
                return new AccelerateDecelerateInterpolator();
            case 22:
                return new AccelerateInterpolator();
            case 23:
                return new BounceInterpolator();
            case 24:
                return new BounceEaseInInterpolator();
            case 25:
                return new BounceEaseOutInterpolator();
            case 26:
                return new BounceEaseInOutInterpolator();
            default:
                return null;
        }
    }

    public static Motion getDurationMotion(DurationMotionEaseStyle durationMotionEaseStyle) {
        if (durationMotionEaseStyle == null) {
            return null;
        }
        int i = durationMotionEaseStyle.style;
        if (i == 100 || i == 20 || i == 22) {
            return createDurationMotionNoCache(durationMotionEaseStyle);
        }
        ConcurrentHashMap<Integer, Motion> concurrentHashMap = sDurationMotionCache;
        Motion motionCreateDurationMotion = concurrentHashMap.get(Integer.valueOf(i));
        if (motionCreateDurationMotion == null && (motionCreateDurationMotion = createDurationMotion(durationMotionEaseStyle.style)) != null) {
            concurrentHashMap.put(Integer.valueOf(durationMotionEaseStyle.style), motionCreateDurationMotion);
        }
        return motionCreateDurationMotion;
    }

    private static Motion createDurationMotionNoCache(DurationMotionEaseStyle durationMotionEaseStyle) {
        double[] dArrCopyOf = Arrays.copyOf(durationMotionEaseStyle.factors, durationMotionEaseStyle.factors.length);
        dArrCopyOf[0] = 1.0d;
        FolmeEase easing = getEasing(durationMotionEaseStyle.style, dArrCopyOf);
        if (easing instanceof SimpleEasing) {
            MotionConverter motionConverter = new MotionConverter(easing.newMotion(), 0.0d, 1.0d);
            motionConverter.setInitialV(((SimpleEasing) easing).startSpeed() * 1.0d);
            return motionConverter;
        }
        return easing.newMotion();
    }

    private static Motion createDurationMotion(int styleDef) {
        FolmeEase easing = getEasing(styleDef, 1.0d);
        if (easing instanceof SimpleEasing) {
            MotionConverter motionConverter = new MotionConverter(easing.newMotion(), 0.0d, 1.0d);
            motionConverter.setInitialV(((SimpleEasing) easing).startSpeed() * 1.0d);
            return motionConverter;
        }
        return easing.newMotion();
    }

    public static FolmeEase getEasing(int i, double... params) {
        if (i != -1) {
            if (i == 200) {
                ensureParamsLength(params, 2, "perlin2");
                return new PerlinEasing(params[0], params[1], PerlinEasing.INTERPOLATOR2);
            }
            if (i == 201) {
                ensureParamsLength(params, 2, "perlin");
                return new PerlinEasing(params[0], params[1], PerlinEasing.INTERPOLATOR);
            }
            switch (i) {
                case 1:
                    break;
                case 2:
                    ensureParamsLength(params, 1, "quadIn");
                    return new QuadInEasing(params[0]);
                case 3:
                    ensureParamsLength(params, 1, "quadOut");
                    return new QuadOutEasing(params[0]);
                case 4:
                    ensureParamsLength(params, 1, "quadInOut");
                    return new QuadInOutEasing(params[0]);
                case 5:
                    ensureParamsLength(params, 1, "cubicIn");
                    return new CubicInEasing(params[0]);
                case 6:
                    ensureParamsLength(params, 1, "cubicOut");
                    return new CubicOutEasing(params[0]);
                case 7:
                    ensureParamsLength(params, 1, "cubicInOut");
                    return new CubicInOutEasing(params[0]);
                case 8:
                    ensureParamsLength(params, 1, "quadIn");
                    return new QuartInEasing(params[0]);
                case 9:
                    ensureParamsLength(params, 1, "quartOut");
                    return new QuartOutEasing(params[0]);
                case 10:
                    ensureParamsLength(params, 1, "quartInOut");
                    return new QuartInOutEasing(params[0]);
                case 11:
                    ensureParamsLength(params, 1, "quintIn");
                    return new CubicBezierEasing(params[0], 0.64d, 0.0d, 0.78d, 0.0d);
                case 12:
                    ensureParamsLength(params, 1, "quintOut");
                    return new CubicBezierEasing(params[0], 0.22d, 1.0d, 0.36d, 1.0d);
                case 13:
                    ensureParamsLength(params, 1, "quintInOut");
                    return new CubicBezierEasing(params[0], 0.83d, 0.0d, 0.17d, 1.0d);
                case 14:
                    ensureParamsLength(params, 1, "sineIn");
                    return new SineInEasing(params[0]);
                case 15:
                    ensureParamsLength(params, 1, "sineOut");
                    return new SineOutEasing(params[0]);
                case 16:
                    ensureParamsLength(params, 1, "sineInOut");
                    return new SineInOutEasing(params[0]);
                case 17:
                    ensureParamsLength(params, 1, "expoIn");
                    return new CubicBezierEasing(params[0], 0.7d, 0.0d, 0.84d, 0.0d);
                case 18:
                    ensureParamsLength(params, 1, "expoOut");
                    return new CubicBezierEasing(params[0], 0.16d, 1.0d, 0.3d, 1.0d);
                case 19:
                    ensureParamsLength(params, 1, "expoInOut");
                    return new CubicBezierEasing(params[0], 0.87d, 0.0d, 0.13d, 1.0d);
                case 20:
                    if (params.length == 0) {
                        throw new IllegalArgumentException("decelerate must provide more than 1 param(s)");
                    }
                    if (params.length > 1) {
                        return new DecelerateEasing(params[1], params[0]);
                    }
                    return new DecelerateEasing(params[0]);
                case 21:
                    ensureParamsLength(params, 1, "accelerateDecelerate");
                    return new AccelerateDecelerateEasing(params[0]);
                case 22:
                    if (params.length == 0) {
                        throw new IllegalArgumentException("accelerateInterpolator must provide more than 1 param(s)");
                    }
                    if (params.length > 1) {
                        return new AccelerateEasing(params[1], params[0]);
                    }
                    return new AccelerateEasing(params[0]);
                case 23:
                    ensureParamsLength(params, 1, "bounce");
                    return new BounceEasing(params[0]);
                case 24:
                    ensureParamsLength(params, 1, "bounceEaseIn");
                    return new BounceInEasing(params[0]);
                case 25:
                    ensureParamsLength(params, 1, "bounceEaseOut");
                    return new BounceOutEasing(params[0]);
                case 26:
                    ensureParamsLength(params, 1, "bounceEaseInOut");
                    return new BounceInOutEasing(params[0]);
                default:
                    switch (i) {
                        case 100:
                            ensureParamsLength(params, 5, "bezier");
                            return new CubicBezierEasing(params[0], params[1], params[2], params[3], params[4]);
                        case 101:
                            ensureParamsLength(params, 3, "springGravity");
                            return new AndroidSpringGravityEasing(params[0], params[1], params[2]);
                        case 102:
                            ensureParamsLength(params, 2, "functionSpring");
                            return new AndroidSpringEasing(params[0], params[1]);
                        case 103:
                            ensureParamsLength(params, 2, "damping");
                            return new AndroidDampingEasing(params[0], params[1]);
                        default:
                            throw new IllegalArgumentException("unknown style: " + i);
                    }
            }
        }
        ensureParamsLength(params, 1, "linear");
        return new LinearEasing(params[0]);
    }

    private static void ensureParamsLength(double[] params, int i, String name) {
        if (params.length == i) {
            return;
        }
        throw new IllegalArgumentException(name + " must provide " + i + " param(s)");
    }

    public static class SpringInterpolator implements TimeInterpolator {
        private float c;
        private float c2;
        private float k;
        private float r;
        private float w;
        private float damping = 0.95f;
        private float response = 0.6f;
        private float initial = -1.0f;
        private float c1 = -1.0f;
        private float m = 1.0f;
        private long duration = 1000;

        public SpringInterpolator() {
            updateParameters();
        }

        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float input) {
            float f2 = (input / 1000.0f) * this.duration;
            return (float) ((Math.pow(2.718281828459045d, this.r * f2) * ((this.c1 * Math.cos(this.w * f2)) + (this.c2 * Math.sin(this.w * f2)))) + 1.0d);
        }

        public float getDamping() {
            return this.damping;
        }

        public float getResponse() {
            return this.response;
        }

        public SpringInterpolator setDamping(float f) {
            this.damping = f;
            updateParameters();
            return this;
        }

        public SpringInterpolator setResponse(float f) {
            this.response = f;
            updateParameters();
            return this;
        }

        public SpringInterpolator setDuration(long d) {
            this.duration = d;
            return this;
        }

        private void updateParameters() {
            double d = this.damping;
            double d2 = 6.283185307179586d / this.response;
            float f = this.m;
            this.k = (float) (d2 * d2 * f);
            float f2 = (float) (d * 2.0d * d2 * f);
            this.c = f2;
            double d3 = f2 / f;
            this.r = (float) (-(d3 / 2.0d));
            float fSqrt = ((float) Math.sqrt(-((d3 * d3) - ((this.k / f) * 4.0d)))) / 2.0f;
            this.w = fSqrt;
            this.c2 = (0.0f - (this.r * this.initial)) / fSqrt;
        }
    }
}

package org.miui.animation.internal;

import android.animation.FloatEvaluator;
import android.animation.IntEvaluator;
import android.animation.TimeInterpolator;
import android.animation.TypeEvaluator;
import android.util.Log;
import org.miui.animation.FolmeFactory;
import org.miui.animation.IAnimTarget;
import org.miui.animation.function.Differentiable;
import org.miui.animation.motion.Motion;
import org.miui.animation.physics.AccelerateOperator;
import org.miui.animation.physics.EquilibriumChecker;
import org.miui.animation.physics.FrictionOperator;
import org.miui.animation.physics.PhysicsOperator;
import org.miui.animation.physics.SpringOperator;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.EaseManager;
import org.miui.animation.utils.LogUtils;

/* loaded from: classes2.dex */
public class FolmeCore {
    private static final long LONGEST_DURATION_NANOS = 10000000000L;
    public static final long NANOS_TO_MS = 1000000;
    public static final long NANOS_TO_S = 1000000000;
    static final SpringOperator sSpring = new SpringOperator();
    static final AccelerateOperator sAccelerate = new AccelerateOperator();
    static final FrictionOperator sFriction = new FrictionOperator();
    static IntEvaluator sIntEvaluator = new IntEvaluator();
    static FloatEvaluator sFloatEvaluator = new FloatEvaluator();
    static final ThreadLocal<EquilibriumChecker> mCheckerLocal = new ThreadLocal<>();

    private static float regulateProgress(float progress) {
        if (progress > 1.0f) {
            return 1.0f;
        }
        if (progress < 0.0f) {
            return 0.0f;
        }
        return progress;
    }

    public static void doAnimationFrame(IAnimTarget iAnimTarget, boolean isArgbTask, AnimData animData, long totalTNanos, double delta, int frameCount) {
        long j2 = totalTNanos - animData.startTime;
        if (EaseManager.isPhysicsStyle(animData.ease.style)) {
            updatePhysicsAnim(iAnimTarget, animData, isArgbTask, j2, delta, frameCount);
            return;
        }
        if (EaseManager.isPhysicsMotionStyle(animData.ease.style)) {
            updatePhysicsMotionAnim(animData, j2);
            return;
        }
        EaseManager.EaseStyle easeStyle = animData.ease;
        if (easeStyle instanceof EaseManager.InterpolateEaseStyle) {
            updateInterpolatorAnim(animData, isArgbTask, j2 / 1000000);
        } else if (EaseManager.isDurationMotionStyle(easeStyle.style)) {
            updateDurationMotionAnim(animData, isArgbTask, j2);
        }
    }

    @Deprecated
    private static void updateInterpolatorAnim(AnimData animData, boolean isArgbTask, long totalTimeMs) {
        EaseManager.InterpolateEaseStyle interpolateEaseStyle = (EaseManager.InterpolateEaseStyle) animData.ease;
        TimeInterpolator interpolator = EaseManager.getInterpolator(interpolateEaseStyle);
        if (totalTimeMs < interpolateEaseStyle.duration) {
            animData.progress = interpolator.getInterpolation((float) totalTimeMs / (float) interpolateEaseStyle.duration);
        } else {
            animData.setOp((byte) 3);
            animData.progress = 1.0d;
        }
        if (isArgbTask) {
            animData.value = ((Integer) CommonUtils.sArgbEvaluator.evaluate((float) animData.progress, Integer.valueOf((int) animData.startValue), Integer.valueOf((int) animData.targetValue))).doubleValue();
        } else {
            animData.value = evaluateValue(animData, (float) animData.progress);
        }
        if (Double.isInfinite(animData.value)) {
            Log.e("miuix_anim", "updateInterpolatorAnim data.value isInfinite!  data.ease " + interpolateEaseStyle + " totalTime_ms " + totalTimeMs + " interpolator " + interpolator + " data.progress " + animData.progress);
        }
    }

    private static double evaluateValue(AnimData animData, float progress) {
        TypeEvaluator evaluator = getEvaluator(animData.property);
        if (evaluator instanceof IntEvaluator) {
            return ((IntEvaluator) evaluator).evaluate(progress, Integer.valueOf((int) animData.startValue), Integer.valueOf((int) animData.targetValue)).doubleValue();
        }
        return ((FloatEvaluator) evaluator).evaluate(progress, (Number) Float.valueOf((float) animData.startValue), (Number) Float.valueOf((float) animData.targetValue)).doubleValue();
    }

    private static TypeEvaluator getEvaluator(FloatProperty floatProperty) {
        if (floatProperty instanceof IIntValueProperty) {
            return sIntEvaluator;
        }
        return sFloatEvaluator;
    }

    private static void updatePhysicsAnim(IAnimTarget iAnimTarget, AnimData animData, boolean isArgbTask, long totalTimeNanos, double delta, int frameCount) {
        FolmeEngine engine = FolmeFactory.getEngine();
        if (engine == null) {
            return;
        }
        EquilibriumChecker equilibriumChecker = (EquilibriumChecker) CommonUtils.getLocal(engine.getObjPool(), mCheckerLocal, EquilibriumChecker.class);
        if (animData.property.getMinVisibleChange() == -1.0f) {
            FloatProperty floatProperty = animData.property;
            floatProperty.setMinVisibleChange(iAnimTarget.getMinVisibleChange(floatProperty.getName()));
        }
        equilibriumChecker.init(animData.property, animData.targetValue);
        for (int i2 = 0; i2 < frameCount; i2++) {
            if (isArgbTask) {
                doArgbPhysicsCalculation(animData, delta);
            } else {
                doPhysicsCalculation(animData, delta);
            }
            if (!isAnimRunning(equilibriumChecker, animData.property, animData.ease.style, animData.value, animData.velocity, totalTimeNanos)) {
                animData.setOp((byte) 3);
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("----- updatePhysicsAnim data.setOp(AnimTask.OP_END)", new Object[0]);
                }
                setFinishValue(animData);
                return;
            }
        }
    }

    private static void updateDurationMotionAnim(AnimData animData, boolean isArgbTask, long j) {
        EaseManager.DurationMotionEaseStyle durationMotionEaseStyle = (EaseManager.DurationMotionEaseStyle) animData.ease;
        double d = j / (durationMotionEaseStyle.factors[0] * 1000000.0d);
        Motion durationMotion = EaseManager.getDurationMotion(durationMotionEaseStyle);
        if (d > 1.0d) {
            animData.progress = durationMotion.stopPosition();
            animData.value = animData.targetValue;
            animData.velocity = durationMotion.stopSpeed();
            animData.setOp((byte) 3);
        } else {
            Differentiable differentiableSolve = durationMotion.solve();
            double dApply = differentiableSolve.apply(d);
            animData.progress = dApply;
            if (isArgbTask) {
                animData.value = ((Integer) CommonUtils.sArgbEvaluator.evaluate((float) dApply, Integer.valueOf((int) animData.startValue), Integer.valueOf((int) animData.targetValue))).doubleValue();
            } else {
                double d2 = animData.startValue;
                animData.value = d2 + ((animData.targetValue - d2) * dApply);
            }
            animData.velocity = differentiableSolve.derivative().apply(d);
        }
        if (Double.isInfinite(animData.value)) {
            Log.e("miuix_anim", "updateDurationMotionAnim data.value isInfinite!  data.ease " + durationMotionEaseStyle + " totalTimeNanos " + j + " data.progress " + animData.progress);
        }
    }

    private static void updatePhysicsMotionAnim(AnimData animData, long totalTimeNanos) {
        Motion motion = ((EaseManager.PhysicsMotionEaseStyle) animData.ease).motion;
        double dFinishTime = motion.finishTime();
        double d = animData.duration;
        if (Double.isFinite(dFinishTime) && d >= dFinishTime) {
            animData.value = ((animData.targetValue - animData.startValue) * motion.stopPosition()) + animData.startValue;
            animData.velocity = motion.stopSpeed();
            animData.setOp((byte) 3);
        } else {
            Differentiable differentiableSolve = motion.solve();
            animData.value = ((animData.targetValue - animData.startValue) * differentiableSolve.apply(d)) + animData.startValue;
            animData.velocity = differentiableSolve.derivative().apply(d);
        }
    }

    private static void setFinishValue(AnimData animData) {
        if (isUsingSpringPhy(animData)) {
            animData.value = animData.targetValue;
        }
    }

    private static void doPhysicsCalculation(AnimData animData, double d) {
        boolean z;
        String str;
        String str2;
        String str3;
        char c;
        char c2;
        char c3;
        String str4;
        String str5;
        String str6;
        double d2 = animData.velocity;
        PhysicsOperator phyOperator = getPhyOperator(animData.ease.style);
        if (phyOperator == null || (((z = phyOperator instanceof SpringOperator)) && AnimValueUtils.isInvalid(animData.targetValue))) {
            animData.value = animData.targetValue;
            animData.velocity = 0.0d;
            return;
        }
        if (z) {
            if (animData.frameCount != 1) {
                str = " data.targetValue ";
                str2 = " delta ";
                str3 = "miuix_anim";
                c = 2;
                c2 = 1;
                c3 = 0;
                str4 = " data.velocity ";
                str5 = " data.ease.parameters ";
                str6 = "doPhysicsCalculation data.value isInfinite! startVelocity ";
            } else {
                double d3 = animData.value;
                double d4 = animData.ease.factors[0];
                c2 = 1;
                double[] dArr = animData.ease.parameters;
                str3 = "miuix_anim";
                str5 = " data.ease.parameters ";
                str6 = "doPhysicsCalculation data.value isInfinite! startVelocity ";
                str4 = " data.velocity ";
                str = " data.targetValue ";
                c3 = 0;
                str2 = " delta ";
                c = 2;
                SpringOperator.updateValues(animData, d4, dArr[1], dArr[2], d, false);
                animData.value = d3;
            }
            double d5 = animData.ease.factors[c3];
            double[] dArr2 = animData.ease.parameters;
            SpringOperator.updateValues(animData, d5, dArr2[c2], dArr2[c], d, false);
            if (Double.isInfinite(animData.value)) {
                Log.e(str3, str6 + d2 + str5 + animData.ease.parameters + str2 + d + str + animData.targetValue + str4 + animData.velocity);
                return;
            }
            return;
        }
        double[] dArr3 = animData.ease.parameters;
        double dUpdateVelocity = phyOperator.updateVelocity(d2, dArr3[0], dArr3[1], d, animData.targetValue, animData.value);
        double d6 = animData.value + ((animData.velocity + dUpdateVelocity) * 0.5d * d);
        animData.value = d6;
        if (Double.isInfinite(d6)) {
            Log.e("miuix_anim", "doPhysicsCalculation data.value isInfinite! startVelocity " + d2 + " velocity " + dUpdateVelocity + " data.ease.parameters " + animData.ease.parameters + " delta " + d + " data.targetValue " + animData.targetValue + " data.velocity " + animData.velocity);
        }
        animData.velocity = dUpdateVelocity;
    }

    private static void doArgbPhysicsCalculation(AnimData animData, double delta) {
        AnimData animData2;
        int i;
        boolean z;
        int i2;
        double d2 = animData.velocity;
        PhysicsOperator phyOperator = getPhyOperator(animData.ease.style);
        if (phyOperator == null || (((z = phyOperator instanceof SpringOperator)) && AnimValueUtils.isInvalid(animData.targetValue))) {
            animData2 = animData;
            i = 0;
            animData2.value = 1.0d;
            animData2.velocity = 0.0d;
        } else if (z) {
            if (animData.frameCount == 1) {
                double d3 = animData.progress;
                double d4 = animData.ease.factors[0];
                double[] dArr = animData.ease.parameters;
                i2 = 0;
                SpringOperator.updateValues(animData, d4, dArr[1], dArr[2], delta, true);
                animData.progress = d3;
            } else {
                i2 = 0;
            }
            double d5 = animData.ease.factors[i2];
            double[] dArr2 = animData.ease.parameters;
            SpringOperator.updateValues(animData, d5, dArr2[1], dArr2[2], delta, true);
            animData2 = animData;
            i = i2;
        } else {
            double[] dArr3 = animData.ease.parameters;
            i = 0;
            animData2 = animData;
            double dUpdateVelocity = phyOperator.updateVelocity(d2, dArr3[0], dArr3[1], delta, 1.0d, animData.progress);
            double d6 = animData2.progress + ((animData2.velocity + dUpdateVelocity) * 0.5d * delta);
            animData2.progress = d6;
            if (d6 > 1.0d) {
                animData2.progress = 1.0d;
            } else if (d6 < 0.0d) {
                animData2.progress = 0.0d;
            }
            animData2.velocity = dUpdateVelocity;
        }
        Integer num = (Integer) CommonUtils.sArgbEvaluator.evaluate((float) animData2.progress, Integer.valueOf((int) animData2.startValue), Integer.valueOf((int) animData2.targetValue));
        if (LogUtils.isLogFrameEnable() || LogUtils.isLogDetailEnable()) {
            LogUtils.debug("doArgbPhysics p='" + animData2.property.getName() + "' color=" + Integer.toHexString(num.intValue()) + " fraction=" + animData2.progress, new Object[i]);
        }
        animData2.value = num.doubleValue();
    }

    public static boolean isAnimRunning(EquilibriumChecker equilibriumChecker, FloatProperty floatProperty, int easeStyle, double value, double velocity, long totalTimeNanos) {
        boolean zIsAtEquilibrium = equilibriumChecker.isAtEquilibrium(easeStyle, value, velocity);
        boolean z = !zIsAtEquilibrium;
        if (!zIsAtEquilibrium && totalTimeNanos > 10000000000L) {
            z = false;
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("animation for " + floatProperty.getName() + " stopped for running time too long, totalTime_nanos = " + totalTimeNanos, new Object[0]);
            }
        }
        return z;
    }

    public static PhysicsOperator getPhyOperator(int style) {
        if (style == -4) {
            return sFriction;
        }
        if (style == -3) {
            return sAccelerate;
        }
        if (style != -2) {
            return null;
        }
        return sSpring;
    }

    @Deprecated
    public static float getVelocityThreshold() {
        EquilibriumChecker equilibriumChecker;
        FolmeEngine engine = FolmeFactory.getEngine();
        if (engine == null || (equilibriumChecker = (EquilibriumChecker) CommonUtils.getLocal(engine.getObjPool(), mCheckerLocal, EquilibriumChecker.class)) == null) {
            return 0.0f;
        }
        return equilibriumChecker.getVelocityThreshold();
    }

    private static boolean isUsingSpringPhy(AnimData animData) {
        return animData.ease.style == -2;
    }
}

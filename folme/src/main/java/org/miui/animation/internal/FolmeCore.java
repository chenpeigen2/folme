package org.miui.animation.internal;

import android.animation.FloatEvaluator;
import android.animation.IntEvaluator;
import android.animation.TimeInterpolator;
import android.animation.TypeEvaluator;
import android.util.Log;

import org.miui.animation.FolmeEase;
import org.miui.animation.IAnimTarget;
import org.miui.animation.easing.SpringEasing;
import org.miui.animation.function.Differentiable;
import org.miui.animation.motion.AndroidMotion;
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

/**
 * @hide
 */
public class FolmeCore {
    private static final long LONGEST_DURATION_NANOS = 10000000000L; // 10S base nanos
    public static final long NANOS_TO_MS = 1000000L;
    public static final long NANOS_TO_S = 1000000000L;

    static final SpringOperator sSpring = new SpringOperator();
    static final AccelerateOperator sAccelerate = new AccelerateOperator();
    static final FrictionOperator sFriction = new FrictionOperator();
    static IntEvaluator sIntEvaluator = new IntEvaluator();
    static FloatEvaluator sFloatEvaluator = new FloatEvaluator();

    static final ThreadLocal<EquilibriumChecker> mCheckerLocal = new ThreadLocal<>();

    // delta 单位:秒
    public static void doAnimationFrame(IAnimTarget target, boolean isArgbTask, AnimData data, long totalTNanos,
                                        double delta, int frameCount) {
        long totalTimeNanos = totalTNanos - data.startTime;
        if (EaseManager.isPhysicsStyle(data.ease.style)) {
            updatePhysicsAnim(target, data, isArgbTask, totalTimeNanos, delta, frameCount);
        } else if (EaseManager.isPhysicsMotionStyle(data.ease.style)) {
            updatePhysicsMotionAnim(data, totalTimeNanos);
        } else if (data.ease instanceof EaseManager.InterpolateEaseStyle) {
            updateInterpolatorAnim(data, isArgbTask, totalTimeNanos / NANOS_TO_MS);
        } else if (EaseManager.isDurationMotionStyle(data.ease.style)) {
            updateDurationMotionAnim(data, isArgbTask, totalTimeNanos);
        }
    }

    @Deprecated
    private static void updateInterpolatorAnim(AnimData data, boolean isArgbTask, long totalTimeMs) {
        EaseManager.InterpolateEaseStyle ease = (EaseManager.InterpolateEaseStyle) data.ease;
        TimeInterpolator interpolator = EaseManager.getInterpolator(ease);
        if (totalTimeMs < ease.duration) {
            data.progress = interpolator.getInterpolation((float) totalTimeMs / (float) ease.duration);
        } else {
            data.setOp(AnimTask.OP_END);
            data.progress = 1f;
        }
        if (isArgbTask) {
            Integer animValue = (Integer) CommonUtils.sArgbEvaluator
                    .evaluate((float) data.progress, (int) data.startValue, (int) data.targetValue);
            data.value = animValue.doubleValue();
        } else {
            data.value = evaluateValue(data, (float) data.progress);
        }
        if (Double.isInfinite(data.value)) {
            Log.e(CommonUtils.TAG, "updateInterpolatorAnim data.value isInfinite! " +
                    " data.ease " + ease +
                    " totalTime_ms " + totalTimeMs +
                    " interpolator " + interpolator +
                    " data.progress " + data.progress);
        }
    }

    private static double evaluateValue(AnimData data, float progress) {
        TypeEvaluator evaluator = getEvaluator(data.property);
        if (evaluator instanceof IntEvaluator) {
            Integer value = ((IntEvaluator) evaluator).evaluate(progress,
                    (int) data.startValue,
                    (int) data.targetValue);
            return value.doubleValue();
        } else {
            Float value = ((FloatEvaluator) evaluator).evaluate(progress,
                    (float) data.startValue,
                    (float) data.targetValue);
            return value.doubleValue();
        }
    }

    private static TypeEvaluator getEvaluator(FloatProperty property) {
        if (property instanceof IIntValueProperty) {
            return sIntEvaluator;
        } else {
            return sFloatEvaluator;
        }
    }

    // delta 单位:秒
    private static void updatePhysicsAnim(IAnimTarget target, AnimData data, boolean isArgbTask,
                                          long totalTimeNanos, double delta, int frameCount) {
        EquilibriumChecker checker = CommonUtils.getLocal(mCheckerLocal, EquilibriumChecker.class);
        if (data.property.getMinVisibleChange() == -1f) {
            data.property.setMinVisibleChange(target.getMinVisibleChange(data.property.getName()));
        }
        checker.init(data.property, data.targetValue);
        for (int i = 0; i < frameCount; i++) {
            if (isArgbTask) {
                doArgbPhysicsCalculation(data, delta);
            } else {
                doPhysicsCalculation(data, delta);
            }
            // 使用 EquilibriumChecker 判断动画是否结束
            if (!isAnimRunning(checker, data.property, data.ease.style,
                    data.value, data.velocity, totalTimeNanos)) {
                data.setOp(AnimTask.OP_END);
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("----- updatePhysicsAnim data.setOp(AnimTask.OP_END)");
                }
                setFinishValue(data);
                break;
            }
        }
    }

    private static void updateDurationMotionAnim(AnimData data, boolean isArgbTask, long totalTimeNanos) {
        EaseManager.DurationMotionEaseStyle ease = (EaseManager.DurationMotionEaseStyle) data.ease;
        // 创建的DurationMotionEaseStyle 内部duration均为1.0，实际时间以时间缩放比即scale的形式体现
        // 假设动画时间为200ms，当前进行了100ms，则scale = 100.0 / 200.0 = 0.5
        double scale = totalTimeNanos / (NANOS_TO_MS * ease.factors[0]);
        Motion motion = EaseManager.getDurationMotion(ease);
        if (scale > 1.0) {
            data.progress = motion.stopPosition();
            data.value = data.targetValue;
            data.velocity = motion.stopSpeed();
            data.setOp(AnimTask.OP_END);
        } else {
            Differentiable differentiable = motion.solve();
            data.progress = differentiable.apply(scale);
            if (isArgbTask) {
                Integer animValue = (Integer) CommonUtils.sArgbEvaluator
                        .evaluate((float) data.progress, (int) data.startValue, (int) data.targetValue);
                data.value = animValue.doubleValue();
            } else {
                data.value = data.startValue + (data.targetValue - data.startValue) * data.progress;
            }
            data.velocity = differentiable.derivative().apply(scale);
        }
        if (Double.isInfinite(data.value)) {
            Log.e(CommonUtils.TAG, "updateDurationMotionAnim data.value isInfinite! " +
                    " data.ease " + ease +
                    " totalTimeNanos " + totalTimeNanos +
                    " data.progress " + data.progress);
        }
    }

    private static void updatePhysicsMotionAnim(AnimData data, long totalTimeNanos) {
        EaseManager.PhysicsMotionEaseStyle physicStyle = (EaseManager.PhysicsMotionEaseStyle) data.ease;
        Motion motion = physicStyle.motion;
        if (motion == null) {
            // when ease is SpringFunction
            physicStyle.motion = ((SpringEasing) FolmeEase.get(physicStyle.style, physicStyle.factors))
                    .newMotion(1.0);
            motion = physicStyle.motion;
            ((AndroidMotion) motion).setThreshold(1e-6f);
        }
        double finishTime = motion.finishTime();
        double elapsedTime = totalTimeNanos * 1.0 / NANOS_TO_S;
        if (Double.isFinite(finishTime) && elapsedTime >= finishTime) {
            data.value = (data.targetValue - data.startValue) * motion.stopPosition() + data.startValue;
            data.velocity = motion.stopSpeed();
            data.setOp(AnimTask.OP_END);
        } else {
            Differentiable differentiable = motion.solve();
            data.value = (data.targetValue - data.startValue) * differentiable.apply(elapsedTime) + data.startValue;
            data.velocity = differentiable.derivative().apply(elapsedTime);
        }
    }

    private static void setFinishValue(AnimData data) {
        if (!isUsingSpringPhy(data)) {
            return;
        }
        data.value = data.targetValue;
    }

    // delta 单位:秒
    private static void doPhysicsCalculation(AnimData data, double delta) {
        double startVelocity = data.velocity;
        PhysicsOperator op = getPhyOperator(data.ease.style);
        if (op == null || (op instanceof SpringOperator
                && AnimValueUtils.isInvalid(data.targetValue))) {
            data.value = data.targetValue;
            data.velocity = 0;
        } else {
            double velocity = op.updateVelocity(startVelocity,
                    data.ease.parameters[0],
                    data.ease.parameters[1],
                    delta, data.targetValue, data.value);
            // value += (preSpeed + speed) / 2 * t
            data.value += (data.velocity + velocity) * 0.5f * delta;
            if (Double.isInfinite(data.value)) {
                Log.e(CommonUtils.TAG, "doPhysicsCalculation data.value isInfinite! " +
                        "startVelocity " + startVelocity +
                        " velocity " + velocity +
                        " data.ease.parameters " + data.ease.parameters +
                        " delta " + delta +
                        " data.targetValue " + data.targetValue +
                        " data.velocity " + data.velocity);
            }
            data.velocity = velocity;
        }
    }

    /**
     * ARGB型计算任务，需要通过算子计算出fraction，也就是progress，
     * 然后使用ARGB估值器计算出当前的颜色，
     * 用当前颜色和目标颜色进行比较来判断动画是否可以结束，
     * 避免虽然已经到达目标值，但progress还没有结束的情况，减少无效绘制
     * 降低计算开销
     * @param data
     * @param delta
     */
    private static void doArgbPhysicsCalculation(AnimData data, double delta) {
        double startVelocity = data.velocity;
        PhysicsOperator op = getPhyOperator(data.ease.style);
        if (op == null || (op instanceof SpringOperator
                && AnimValueUtils.isInvalid(data.targetValue))) {
            data.value = 1.0f;
            data.velocity = 0;
        } else {
            double velocity = op.updateVelocity(startVelocity,
                    data.ease.parameters[0],
                    data.ease.parameters[1],
                    delta, 1.0f, data.progress);
            // value += (preSpeed + speed) / 2 * t
            data.progress += (data.velocity + velocity) * 0.5f * delta;
            // 计算颜色时，需要保证 process在[0,1]内，否则故知其会计算错误
            if (data.progress > 1f) {
                data.progress = 1f;
            } else if (data.progress < 0f) {
                data.progress = 0f;
            }
            data.velocity = velocity;
        }
        Integer animValue = (Integer) CommonUtils.sArgbEvaluator
                .evaluate((float) data.progress, (int) data.startValue, (int) data.targetValue);
        if (LogUtils.isLogFrameEnable() || LogUtils.isLogDetailEnable()) {
            LogUtils.debug("doArgbPhysics p='"+ data.property.getName() + "' color=" + Integer.toHexString(animValue) + " fraction=" + data.progress);
        }
        data.value = animValue.doubleValue();
    }

    private static float regulateProgress(float progress) {
        if (progress > 1f) {
            return 1f;
        } else if (progress < 0f) {
            return 0f;
        }
        return progress;
    }

    static boolean isAnimRunning(EquilibriumChecker checker, FloatProperty property,
                                 int easeStyle, double value,
                                 double velocity, long totalTimeNanos) {
        boolean isRunning = !checker.isAtEquilibrium(easeStyle, value, velocity);
        if (isRunning && totalTimeNanos > LONGEST_DURATION_NANOS) {
            isRunning = false;
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("animation for " + property.getName()
                        + " stopped for running time too long"
                        + ", totalTime_nanos = " + totalTimeNanos
                );
            }
        }
        return isRunning;
    }

    public static PhysicsOperator getPhyOperator(int style) {
        switch (style) {
            case EaseManager.EaseStyleDef.SPRING_PHY:
                return sSpring;
            case EaseManager.EaseStyleDef.ACCELERATE:
                return sAccelerate;
            case EaseManager.EaseStyleDef.FRICTION:
                return sFriction;
            default:
                return null;
        }
    }

    public static float getVelocityThreshold() {
        EquilibriumChecker checker = CommonUtils.getLocal(mCheckerLocal, EquilibriumChecker.class);
        if (checker != null) {
            return checker.getVelocityThreshold();
        }
        return 0f;
    }

    private static boolean isUsingSpringPhy(AnimData data) {
        return data.ease.style == EaseManager.EaseStyleDef.SPRING_PHY;
    }
}

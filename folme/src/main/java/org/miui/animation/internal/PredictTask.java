package org.miui.animation.internal;

import android.animation.TimeInterpolator;

import java.util.ArrayList;
import java.util.List;

import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.physics.PhysicsOperator;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.EaseManager;

/**
 * @hide
 */
public class PredictTask {

    private static final TransitionInfo.IUpdateInfoCreator sCreator = new TransitionInfo.IUpdateInfoCreator() {
        @Override
        public UpdateInfo getUpdateInfo(FloatProperty property) {
            return new UpdateInfo(property);
        }
    };

    public static long predictDuration(IAnimTarget target,
                                       AnimState from, AnimState to, AnimConfigLink configLink) {
        TransitionInfo transInfo = new TransitionInfo(target, from, to, configLink);
        transInfo.initUpdateList(sCreator);
        long deltaTNanos = AndroidEngine.MAX_DELTA;
        double deltaMs = (double) deltaTNanos / CommonUtils.UNIT_MILLIS_SECOND;
        long totalTNanos = deltaTNanos;
        do {
            for (AnimTask task : transInfo.animTasks) {
                AnimTaskStackRunner.doAnimationFrame(task, totalTNanos, deltaTNanos, 1, deltaMs, false);
            }
            AnimStats infoAnimStats = transInfo.getInfoAnimStats();
            if (infoAnimStats.isRunning()) {
                totalTNanos += deltaTNanos;
            } else {
                break;
            }
        } while (true);
        return totalTNanos;
    }

    public static double predictNextValue(IAnimTarget target, AnimState state, FloatProperty property, AnimConfig config) {
        double nextValue = Double.MAX_VALUE;
        AnimSpecialConfig sc = config.getSpecialConfig(property);
        EaseManager.EaseStyle ease = AnimConfigUtils.getEase(state.getConfig(), sc);
        float value = target.getValue(property);
        double currentVlocity = target.getVelocity(property);
        List<TransitionInfo> mTransList = new ArrayList<>();
        List<UpdateInfo> updateList = new ArrayList<>();
        target.animManager.addToTransitionInfoList(mTransList);

        UpdateInfo updateInfo = null;
        for (TransitionInfo info : mTransList) {
            // 直接遍历 info.updateList 会影响性能
            updateList.clear();
            updateList.addAll(info.updateList);
            if (info.containsProperty(property)) {
                updateInfo = UpdateInfo.findBy(info.updateList, property);
            }
        }
        if (updateInfo != null) {
            double delta = (double) AndroidEngine.getInst().getAverageDeltaNanos() / CommonUtils.UNIT_MILLIS_SECOND;
            if (EaseManager.isPhysicsStyle(ease.style) && ease.parameters != null) {
                PhysicsOperator op = FolmeCore.getPhyOperator(ease.style);
                if (AnimValueUtils.isInvalid(updateInfo.animInfo.targetValue)) {
                    return nextValue;
                }

                double velocity = op.updateVelocity(currentVlocity,
                        ease.parameters[0],
                        ease.parameters[1],
                        delta, updateInfo.animInfo.targetValue, value);
                nextValue = value + (currentVlocity + velocity) * 0.5f * delta;
            } else {
                EaseManager.InterpolateEaseStyle interpolateEase = (EaseManager.InterpolateEaseStyle) ease;
                TimeInterpolator interpolator = EaseManager.getInterpolator(interpolateEase);
                long totalTime = System.currentTimeMillis() - updateInfo.animInfo.startTime + (long) delta;
                if (totalTime < interpolateEase.duration) {
                    nextValue = interpolator.getInterpolation((float) totalTime / (float) interpolateEase.duration);
                } else {
                    nextValue = updateInfo.animInfo.targetValue;
                }
            }
        }

        return nextValue;
    }

    public static double predictNextVelocity(IAnimTarget target, AnimState state, FloatProperty property, AnimConfig config) {
        double nextVelocity = Double.MAX_VALUE;
        AnimSpecialConfig sc = config.getSpecialConfig(property);
        EaseManager.EaseStyle ease = AnimConfigUtils.getEase(state.getConfig(), sc);
        float value = target.getValue(property);
        double currentVelocity = target.getVelocity(property);
        List<TransitionInfo> mTransList = new ArrayList<>();
        List<UpdateInfo> updateList = new ArrayList<>();
        target.animManager.addToTransitionInfoList(mTransList);

        UpdateInfo updateInfo = null;
        for (TransitionInfo info : mTransList) {
            // 直接遍历 info.updateList 会影响性能
            updateList.clear();
            updateList.addAll(info.updateList);
            if (info.containsProperty(property)) {
                updateInfo = UpdateInfo.findBy(updateList, property);
            }
        }
        if (updateInfo != null) {
            if (EaseManager.isPhysicsStyle(ease.style) && ease.parameters != null) {
                double deltaMs = (double) AndroidEngine.getInst().getAverageDeltaNanos() / CommonUtils.UNIT_MILLIS_SECOND;
                PhysicsOperator op = FolmeCore.getPhyOperator(ease.style);
                if (AnimValueUtils.isInvalid(updateInfo.animInfo.targetValue)) {
                    return nextVelocity;
                }
                nextVelocity = op.updateVelocity(currentVelocity,
                        ease.parameters[0],
                        ease.parameters[1],
                        deltaMs, updateInfo.animInfo.targetValue, value);
            } else {
                //no velocity
            }
        }
        return nextVelocity;
    }
}

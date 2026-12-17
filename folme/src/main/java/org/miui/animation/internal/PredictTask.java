package org.miui.animation.internal;

import android.animation.TimeInterpolator;
import android.util.Log;
import java.util.ArrayList;
import java.util.Iterator;
import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.internal.TransitionInfo;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.physics.PhysicsOperator;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.EaseManager;

/* loaded from: classes2.dex */
public class PredictTask {
    static final TransitionInfo.IUpdateInfoCreator sCreator = new TransitionInfo.IUpdateInfoCreator() { // from class: org.miui.animation.internal.PredictTask.1
        @Override // org.miui.animation.internal.TransitionInfo.IUpdateInfoCreator
        public UpdateInfo getUpdateInfo(FloatProperty floatProperty) {
            return new UpdateInfo(floatProperty);
        }
    };

    public static long predictDuration(IAnimTarget iAnimTarget, AnimState animState, AnimState animState2, AnimConfigLink animConfigLink) {
        TransitionInfo transitionInfo = new TransitionInfo(iAnimTarget, animState, animState2, animConfigLink);
        transitionInfo.initUpdateList(sCreator);
        if (transitionInfo.animTasks.isEmpty()) {
            Log.w("miuix_anim", "warning!! predictDuration failed! info " + transitionInfo + " trace:" + Log.getStackTraceString(new Throwable()));
            return 0L;
        }
        double d = 16666666 / 1.0E9d;
        long j = 16666666;
        while (true) {
            Iterator<AnimTask> it = transitionInfo.animTasks.iterator();
            while (it.hasNext()) {
                AnimTaskStackRunner.doAnimationFrame(it.next(), j, 16666666L, 1, d, false);
            }
            if (!transitionInfo.getInfoAnimStats().isRunning()) {
                AnimTaskStackRunner.animDataLocal.remove();
                return (long) (j / 1000000.0d);
            }
            j += 16666666;
        }
    }

    public static double predictNextValue(IAnimTarget iAnimTarget, AnimState animState, FloatProperty floatProperty, AnimConfig animConfig) {
        AndroidEngine inst;
        EaseManager.EaseStyle ease = AnimConfigUtils.getEase(animState.getConfig(), animConfig.getSpecialConfig(floatProperty));
        float value = iAnimTarget.getValue(floatProperty);
        double velocity = iAnimTarget.getVelocity(floatProperty);
        ArrayList<TransitionInfo> arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        iAnimTarget.animManager.addToTransitionInfoList(arrayList);
        UpdateInfo updateInfoFindBy = null;
        for (TransitionInfo transitionInfo : arrayList) {
            arrayList2.clear();
            arrayList2.addAll(transitionInfo.updateList);
            if (transitionInfo.containsPropertyInUpdateList(floatProperty)) {
                updateInfoFindBy = UpdateInfo.findBy(transitionInfo.updateList, floatProperty);
            }
        }
        if (updateInfoFindBy == null || (inst = AndroidEngine.getInst()) == null) {
            return Double.MAX_VALUE;
        }
        double averageDeltaNanos = inst.getAverageDeltaNanos() / 1.0E9d;
        if (EaseManager.isPhysicsStyle(ease.style) && ease.parameters != null) {
            PhysicsOperator phyOperator = FolmeCore.getPhyOperator(ease.style);
            if (AnimValueUtils.isInvalid(updateInfoFindBy.animInfo.targetValue)) {
                return Double.MAX_VALUE;
            }
            double[] dArr = ease.parameters;
            double d = value;
            return d + ((velocity + phyOperator.updateVelocity(velocity, dArr[0], dArr[1], averageDeltaNanos, updateInfoFindBy.animInfo.targetValue, d)) * 0.5d * averageDeltaNanos);
        }
        EaseManager.InterpolateEaseStyle interpolateEaseStyle = (EaseManager.InterpolateEaseStyle) ease;
        TimeInterpolator interpolator = EaseManager.getInterpolator(interpolateEaseStyle);
        long jCurrentTimeMillis = System.currentTimeMillis();
        AnimInfo animInfo = updateInfoFindBy.animInfo;
        long j = (jCurrentTimeMillis - animInfo.startTime) + ((long) averageDeltaNanos);
        if (interpolator != null) {
            if (j < interpolateEaseStyle.duration) {
                return interpolator.getInterpolation((float) j / (float) interpolateEaseStyle.duration);
            }
        }
        return animInfo.targetValue;
    }

    public static double predictNextVelocity(IAnimTarget iAnimTarget, AnimState animState, FloatProperty floatProperty, AnimConfig animConfig) {
        AndroidEngine inst;
        EaseManager.EaseStyle ease = AnimConfigUtils.getEase(animState.getConfig(), animConfig.getSpecialConfig(floatProperty));
        float value = iAnimTarget.getValue(floatProperty);
        double velocity = iAnimTarget.getVelocity(floatProperty);
        ArrayList<TransitionInfo> arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        iAnimTarget.animManager.addToTransitionInfoList(arrayList);
        UpdateInfo updateInfoFindBy = null;
        for (TransitionInfo transitionInfo : arrayList) {
            arrayList2.clear();
            arrayList2.addAll(transitionInfo.updateList);
            if (transitionInfo.containsPropertyInUpdateList(floatProperty)) {
                updateInfoFindBy = UpdateInfo.findBy(arrayList2, floatProperty);
            }
        }
        if (updateInfoFindBy == null || !EaseManager.isPhysicsStyle(ease.style) || ease.parameters == null || (inst = AndroidEngine.getInst()) == null) {
            return Double.MAX_VALUE;
        }
        double averageDeltaNanos = inst.getAverageDeltaNanos() / 1.0E9d;
        PhysicsOperator phyOperator = FolmeCore.getPhyOperator(ease.style);
        if (AnimValueUtils.isInvalid(updateInfoFindBy.animInfo.targetValue)) {
            return Double.MAX_VALUE;
        }
        double[] dArr = ease.parameters;
        return phyOperator.updateVelocity(velocity, dArr[0], dArr[1], averageDeltaNanos, updateInfoFindBy.animInfo.targetValue, value);
    }
}

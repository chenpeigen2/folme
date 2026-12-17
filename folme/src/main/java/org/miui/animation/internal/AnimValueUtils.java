/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */
package org.miui.animation.internal;

import org.miui.animation.IAnimTarget;
import org.miui.animation.ViewTarget;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.property.ISpecificProperty;
import org.miui.animation.utils.CommonUtils;

/**
 * @hide
 */
public class AnimValueUtils {

    private AnimValueUtils() {}

    public static double getValueOfTarget(IAnimTarget target, FloatProperty property, double value) {
        if (value == Integer.MAX_VALUE) {
            return target.getIntValue((IIntValueProperty) property);
        } else if (value == Float.MAX_VALUE) {
            return target.getValue(property);
        } else {
            return getValue(target, property, value);
        }
    }

    public static double getValue(IAnimTarget target, FloatProperty property, double value) {
        if (property instanceof ISpecificProperty) {
            return ((ISpecificProperty) property).getSpecificValue((float) value);
        } else {
            return getCurTargetValue(target, property, value);
        }
    }

    private static double getCurTargetValue(IAnimTarget target, FloatProperty property, double value) {
        double sig = Math.signum(value);
        double absValue = Math.abs(value);
        if (absValue == AnimState.VIEW_SIZE) {
            return sig * CommonUtils.getSize(target, property);
        }
        double curValue;
        if (target instanceof ViewTarget) {
            curValue = property instanceof IIntValueProperty
                    ? target.getIntValue((IIntValueProperty) property) : target.getValue(property);
        } else {
            // 采用属性名获取curValue来防止用户在setTo或者from中设置的数据类型和to中数据类型不一致的情况
            // e.g. setTo(1f).to(30)
            curValue = target.getDoubleValue(property);
        }
        if (absValue == AnimState.VIEW_POS) {
            return curValue * sig;
        } else {
            return curValue;
        }
    }

    public static boolean isValid(double value) {
        return !isInvalid(value);
    }

    public static boolean isInvalid(double value) {
        return value == Double.MAX_VALUE || value == Float.MAX_VALUE || value == Integer.MAX_VALUE;
    }

    /**
     * trace1: FolmeStat.fromTo -> Scheduler.to -> Scheduler.setup
     *          -> TransitionInfo.initUpdateList
     * trace2: Scheduler.update -> Scheduler.updateTarget -> Scheduler.handleUpdate
     *          -> Scheduler.handleSetTo
     * @param updateInfo
     * @return handle result, {@code true} setTo success, {@code false} setTo failed
     */
    public static boolean handleSetToValue(UpdateInfo updateInfo) {
        AnimInfo animInfo = updateInfo.animInfo;
        if (AnimValueUtils.isValid(animInfo.setToValue)) {
            animInfo.value = animInfo.setToValue;
            animInfo.setToValue = Double.MAX_VALUE;
            return true;
        }
        return false;
    }
}

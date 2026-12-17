package org.miui.animation.listener;

import java.util.Collection;

import org.miui.animation.IAnimTarget;
import org.miui.animation.internal.AnimInfo;
import org.miui.animation.internal.AnimTask;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.utils.LogUtils;

public class UpdateInfo {

    public static UpdateInfo findByName(Collection<UpdateInfo> list, String name) {
        for (UpdateInfo update : list) {
            if (update.property.getName().equals(name)) {
                return update;
            }
        }
        return null;
    }

    public static UpdateInfo findBy(Collection<UpdateInfo> list, FloatProperty property) {
        for (UpdateInfo update : list) {
            if (update.property.equals(property)) {
                return update;
            }
        }
        return null;
    }

    public final FloatProperty property;
    public final boolean useInt;

    public double velocity;
    public int frameCount;
    public boolean isCompleted;
    public boolean justStart;

    /**
     * @hide
     */
    public final AnimInfo animInfo = new AnimInfo();

    public UpdateInfo(FloatProperty property) {
        this.property = property;
        this.useInt = property instanceof IIntValueProperty;
    }

    public Class<?> getType() {
        return property instanceof IIntValueProperty ? int.class : float.class;
    }

    public <T> T getValue(Class<T> clz) {
        if (clz == Float.class || clz == float.class) {
            return (T) Float.valueOf(getFloatValue());
        } else if (clz == Double.class || clz == double.class) {
            return (T) Double.valueOf(animInfo.value);
        } else {
            return (T) Integer.valueOf(getIntValue());
        }
    }

    public float getFloatValue() {
        double setToValue = animInfo.setToValue;
        if (setToValue != Double.MAX_VALUE) {
            return (float) setToValue;
        }
        float value = (float) (animInfo.value >= Float.MAX_VALUE ? Float.MAX_VALUE : animInfo.value);
        if (value == Float.MAX_VALUE) {
            LogUtils.debug("warning value is Float.MAX_VALUE !! correct to startValue " + animInfo.startValue + " " + this);
            animInfo.value = animInfo.startValue;
            return (float) animInfo.startValue;
        }
        return Math.max(-Float.MAX_VALUE, value);
    }

    public int getIntValue() {
        double setToValue = animInfo.setToValue;
        if (setToValue != Double.MAX_VALUE) {
            return (int) setToValue;
        }
        int value = animInfo.value >= Double.MAX_VALUE ? Integer.MAX_VALUE : (int) animInfo.value;
        if (value == Integer.MAX_VALUE) {
            LogUtils.debug("warning value is Integer.MAX_VALUE !! correct to startValue " + animInfo.startValue + " " + this);
            animInfo.value = animInfo.startValue;
            return (int) animInfo.startValue;
        }
        return Math.max(-Integer.MAX_VALUE, value);
    }

    @Override
    public String toString() {
        String value = useInt?Integer.toHexString((int) animInfo.value):Double.toString(animInfo.value);
        return "UpdateInfo{id=" + hashCode() +
                ", p=" + property +
                ", op=" + animInfo.op +
                ", v=" + animInfo.value +
                ", start-v=" + animInfo.startValue +
                ", target-v=" + animInfo.targetValue +
                ", useInt=" + useInt +
                ", completed=" + isCompleted +
                ", v_format=" + value +
                ", setTo-v=" + animInfo.setToValue +
                ", velocity=" + velocity +
                ", start-t=" + animInfo.startTime +
                ", frameCount=" + frameCount +
                ", frameInterval=" + animInfo.frameInterval +
                '}';
    }

    public void reset() {
        isCompleted = false;
        frameCount = 0;
    }

    public void setOp(byte op) {
        isCompleted = op == AnimTask.OP_INVALID || op > AnimTask.OP_UPDATE;
        if (isCompleted && AnimTask.isRunning(animInfo.op)) {
            animInfo.justEnd = true;
        }
        animInfo.op = op;
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("---- UpdateInfo id=" + hashCode(),
                    "name=" + property.getName(),
                    "setOp=" + op,
                    "justEnd=" + animInfo.justEnd,
                    "completed=" + isCompleted
            );
        }
    }

    public boolean isValid() {
        return property != null;
    }

    // work in AnimTask thread (Main or AnimThread)
    public void setTargetValue(IAnimTarget target, boolean ignoreThreadCheck) {
        if (ignoreThreadCheck) {
            if (useInt) {
                target.doSetIntValue((IIntValueProperty) property, getIntValue());
            } else {
                target.doSetValue(property, getFloatValue());
            }
        } else {
            if (useInt) {
                target.setIntValue((IIntValueProperty) property, getIntValue());
            } else {
                target.setValue(property, getFloatValue());
            }
        }
    }
}

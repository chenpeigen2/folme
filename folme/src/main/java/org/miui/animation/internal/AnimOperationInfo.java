package org.miui.animation.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.miui.animation.IAnimTarget;
import org.miui.animation.ValueTarget;
import org.miui.animation.property.FloatProperty;

class AnimOperationInfo {

    public final IAnimTarget target;
    public final byte op;
    public final List<FloatProperty> propList;

    public volatile long sendTime;

    public int usedCount = 0;

    AnimOperationInfo(IAnimTarget target, byte op, String[] names, FloatProperty[] properties) {
        this.op = op;
        this.target = target;
        if (names != null && target instanceof ValueTarget) {
            propList = new ArrayList<>();
            for (String name : names) {
                // 只要名字一样，ValueProperty的hashCode就一样
                propList.add(ValueTarget.getFloatProperty(name));
            }
        } else if (properties != null) {
            propList = Arrays.asList(properties);
        } else {
            propList = null;
        }
    }

    boolean isUsed() {
        int size = propList == null ? 0 : propList.size();
        return size == 0 ? usedCount > 0 : usedCount == size;
    }

    @Override
    public String toString() {
        return "AnimOperationInfo{" +
                "op=" + op +
                ", propList=" + (propList != null ? Arrays.toString(propList.toArray()) : null) +
                ", " + target +
                '}';
    }
}

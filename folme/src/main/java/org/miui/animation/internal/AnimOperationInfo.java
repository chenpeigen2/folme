package org.miui.animation.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.miui.animation.IAnimTarget;
import org.miui.animation.ValueTarget;
import org.miui.animation.property.FloatProperty;

/* loaded from: classes2.dex */
class AnimOperationInfo {
    public final byte op;
    public final List<FloatProperty> propList;
    public volatile long sendTime;
    public final IAnimTarget target;
    public int usedCount = 0;

    public AnimOperationInfo(IAnimTarget iAnimTarget, byte op2, String[] names, FloatProperty[] floatPropertyArr) {
        this.op = op2;
        this.target = iAnimTarget;
        if (names == null || !(iAnimTarget instanceof ValueTarget)) {
            if (floatPropertyArr != null) {
                this.propList = Arrays.asList(floatPropertyArr);
                return;
            } else {
                this.propList = null;
                return;
            }
        }
        this.propList = new ArrayList();
        for (String str : names) {
            this.propList.add(ValueTarget.getFloatProperty(str));
        }
    }

    public boolean isUsed() {
        List<FloatProperty> list = this.propList;
        int size = list == null ? 0 : list.size();
        int i = this.usedCount;
        return size == 0 ? i > 0 : i == size;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("AnimOperationInfo{op=");
        sb.append((int) this.op);
        sb.append(", propList=");
        List<FloatProperty> list = this.propList;
        sb.append(list != null ? Arrays.toString(list.toArray()) : null);
        sb.append(", ");
        sb.append(this.target);
        sb.append('}');
        return sb.toString();
    }
}

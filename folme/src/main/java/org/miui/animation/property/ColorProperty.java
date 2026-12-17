package org.miui.animation.property;

import java.util.Objects;

public class ColorProperty<T> extends FloatProperty<T> implements IIntValueProperty<T> {

    private int mColorValue;

    public ColorProperty(String name) {
        super(name);
    }

    @Override
    public void setValue(T object, float value) {
        // do nothing
    }

    @Override
    public float getValue(T o) {
        return 0;
    }

    @Override
    public void setIntValue(T o, int i) {
        mColorValue = i;
        if (o instanceof ValueTargetObject) {
            ValueTargetObject obj = (ValueTargetObject) o;
            obj.setPropertyValue(getName(), int.class, i);
        }
    }

    @Override
    public int getIntValue(T o) {
        if (o instanceof ValueTargetObject) {
            ValueTargetObject obj = (ValueTargetObject) o;
            mColorValue = obj.getPropertyValue(getName(), int.class);
        }
        return mColorValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ColorProperty that = (ColorProperty) o;
        return mPropertyName.equals(that.mPropertyName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mPropertyName);
    }
}

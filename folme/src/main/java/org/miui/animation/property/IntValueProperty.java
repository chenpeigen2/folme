package org.miui.animation.property;

public class IntValueProperty<T> extends ValueProperty<T> implements IIntValueProperty<T> {

    public IntValueProperty(String name) {
        super(name);
    }

    public IntValueProperty(String name, float minVisibleChange) {
        super(name, minVisibleChange);
    }

    @Override
    public void setIntValue(T o, int i) {
        if (o instanceof ValueTargetObject) {
            ((ValueTargetObject) o).setPropertyValue(getName(), int.class, i);
        }
    }

    @Override
    public int getIntValue(T o) {
        if (o instanceof ValueTargetObject) {
            Integer value = ((ValueTargetObject) o).getPropertyValue(getName(), int.class);
            if (value != null) {
                return value;
            }
        }
        return Integer.MAX_VALUE;
    }

    @Override
    public String toString() {
        return "IntValueProperty@" + hashCode() + "{" +
                "name='" + getName()  + '\'' +
                ",min='" + mMinVisibleChange + '\'' +
                '}';
    }
}

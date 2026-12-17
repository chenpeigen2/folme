package org.miui.animation.property;

/**
 * @hide
 */
public interface IIntValueProperty<T> {
    void setIntValue(T target, int value);
    int getIntValue(T target);
    String getName();
}

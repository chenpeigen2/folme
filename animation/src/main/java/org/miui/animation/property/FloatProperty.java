/*
 * Copyright (C) 2017 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.miui.animation.property;

import android.util.Property;

/**
 * <p>FloatPropertyCompat is an abstraction that can be used to represent a mutable float value that
 * is held in a host object. To access this float value, {@link #setValue(Object, float)} and getter
 * {@link #getValue(Object)} need to be implemented. Both the setter and the getter take the
 * primitive <code>float</code> type and avoids autoboxing and other overhead associated with the
 * <code>Float</code> class.
 *
 */
public abstract class FloatProperty<T> extends Property<T, Float> {
    final String mPropertyName;
    float mMinVisibleChange;

    /**
     * A constructor that takes an identifying name.
     */
    public FloatProperty(String name) {
        this(name, -1f);
    }

    /**
     * A constructor that takes an identifying name.
     */
    public FloatProperty(String name, float minVisibleChange) {
        super(Float.class, name);
        mPropertyName = name;
        mMinVisibleChange = minVisibleChange;
    }

    @Override
    public Float get(T object) {
        if (object == null) {
            return 0f;
        }
        return getValue(object);
    }

    @Override
    final public void set(T object, Float value) {
        if (object != null) {
            setValue(object, value);
        }
    }

    /**
     * Returns the current value that this property represents on the given <code>object</code>.
     *
     * @param object object which this property represents
     * @return the current property value of the given object
     */
    public abstract float getValue(T object);

    /**
     * Sets the value on <code>object</code> which this property represents.
     *
     * @param object object which this property represents
     * @param value new value of the property
     */
    public abstract void setValue(T object, float value);

    /**
     * @hide
     */
    public void setMinVisibleChange(float minVisibleChange) {
        mMinVisibleChange = minVisibleChange;
    }

    public float getMinVisibleChange() {
        return mMinVisibleChange;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "@" + hashCode() + "{" +
                "name='" + mPropertyName + '\'' +
                ",min='" + mMinVisibleChange + '\'' +
                '}';
    }
}

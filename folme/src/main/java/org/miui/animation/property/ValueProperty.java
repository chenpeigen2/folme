package org.miui.animation.property;

import java.util.Objects;

import org.miui.animation.physics.EquilibriumChecker;

public class ValueProperty<T> extends FloatProperty<T> {

    private volatile String mName;

    public ValueProperty(String name) {
        this(name, -1f);
    }

    public ValueProperty(String name, float minVisibleChange) {
        super(name, minVisibleChange);
    }

    @Override
    public String getName() {
        return mName != null ? mName : super.getName();
    }

    public void setName(String name) {
        mName = name;
    }

    @Override
    public float getValue(T o) {
        if (o instanceof ValueTargetObject) {
            Float value = ((ValueTargetObject) o).getPropertyValue(getName(), float.class);
            if (value != null) {
                return value;
            }
        }
        return Float.MAX_VALUE;
    }

    @Override
    public void setValue(T o, float v) {
        if (o instanceof ValueTargetObject) {
            ((ValueTargetObject) o).setPropertyValue(getName(), float.class, v);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || !ValueProperty.class.isAssignableFrom(o.getClass())) return false;
        ValueProperty that = (ValueProperty) o;
        return Objects.equals(getName(), that.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName());
    }

    @Override
    public String toString() {
        return "ValueProperty@" + hashCode() + "{" +
                "name='" + getName()  + '\'' +
                ",min='" + mMinVisibleChange + '\'' +
                '}';
    }

    /**
     * Object's fraction property.
     */
    public static final ValueProperty FRACTION = new ValueProperty("fraction", 1f / 500f);

    /**
     * Object's translationX property.
     */
    public static final ValueProperty TRANSLATION_X =
            new ValueProperty("translationX", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS);

    /**
     * Object's translationY property.
     */
    public static final ValueProperty TRANSLATION_Y =
            new ValueProperty("translationY", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS);

    /**
     * Object's translationZ property.
     */
    public static final ValueProperty TRANSLATION_Z =
            new ValueProperty("translationZ", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS);

    /**
     * Object's scaleX property.
     */
    public static final ValueProperty SCALE =
            new ValueProperty("scale", EquilibriumChecker.MIN_VISIBLE_CHANGE_SCALE);

    /**
     * Object's scaleX property.
     */
    public static final ValueProperty SCALE_X =
            new ValueProperty("scaleX", EquilibriumChecker.MIN_VISIBLE_CHANGE_SCALE);

    /**
     * Object's scaleY property.
     */
    public static final ValueProperty SCALE_Y =
            new ValueProperty("scaleY", EquilibriumChecker.MIN_VISIBLE_CHANGE_SCALE);

    /**
     * Object's rotation property.
     */
    public static final ValueProperty ROTATION =
            new ValueProperty("rotation", EquilibriumChecker.MIN_VISIBLE_CHANGE_ROTATION_DEGREES);

    /**
     * Object's rotationX property.
     */
    public static final ValueProperty ROTATION_X =
            new ValueProperty("rotationX", EquilibriumChecker.MIN_VISIBLE_CHANGE_ROTATION_DEGREES);

    /**
     * Object's rotationY property.
     */
    public static final ValueProperty ROTATION_Y =
            new ValueProperty("rotationY", EquilibriumChecker.MIN_VISIBLE_CHANGE_ROTATION_DEGREES);

    /**
     * Object's x property.
     */
    public static final ValueProperty X =
            new ValueProperty("x", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS);

    /**
     * Object's y property.
     */
    public static final ValueProperty Y =
            new ValueProperty("y", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS);

    /**
     * Object's z property.
     */
    public static final ValueProperty Z =
            new ValueProperty("z", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS);

    /**
     * Object's height property.
     */
    public static final ValueProperty HEIGHT =
            new ValueProperty("height", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS);

    /**
     * Object's width property.
     */
    public static final ValueProperty WIDTH =
            new ValueProperty("width", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS);

    /**
     * Object's alpha property.
     */
    public static final ValueProperty ALPHA =
            new ValueProperty("alpha", EquilibriumChecker.MIN_VISIBLE_CHANGE_ALPHA) {
        @Override
        public void setValue(Object o, float v) {
            if (v > 1.0f) {
                super.setValue(o, 1.0f);
            } else if (v < 0.0f) {
                super.setValue(o, 0.0f);
            }
            super.setValue(o, v);
        }
    };

    /**
     * Object's alpha property.
     */
    public static final ValueProperty ALPHA_INT =
            new IntValueProperty("alphaInt", EquilibriumChecker.MIN_VISIBLE_CHANGE_PIXELS) {
        @Override
        public void setIntValue(Object o, int i) {
            if (i > 255) {
                super.setIntValue(o, 255);
            } else if (i < 0) {
                super.setIntValue(o, 0);
            }
            super.setIntValue(o, i);
        }
    };

    /**
     * Object's colorInt property.
     */
    public static final ColorProperty COLOR_INT = new ColorProperty("colorInt");
}

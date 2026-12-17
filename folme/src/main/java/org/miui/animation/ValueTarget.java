package org.miui.animation;

import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.concurrent.atomic.AtomicInteger;

import org.miui.animation.property.ColorProperty;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.property.IntValueProperty;
import org.miui.animation.property.ValueProperty;
import org.miui.animation.property.ValueTargetObject;
import org.miui.animation.property.ViewProperty;

public class ValueTarget extends IAnimTarget {

    private static final float DEFAULT_MIN_VALUE = 1f / 500f;

    static ITargetCreator sCreator = new ITargetCreator() {
        @Override
        public IAnimTarget createTarget(Object targetObject) {
            return new ValueTarget(Looper.myLooper(), targetObject);
        }
    };

    public static FloatProperty createProperty(String name, Class<?> valueClass) {
        return valueClass == int.class || valueClass == Integer.class
                ? new IntValueProperty(name)
                : new ValueProperty(name);
    }

    private static boolean isPredefinedProperty(Object property) {
        return property instanceof ValueProperty
                || property instanceof ViewProperty
                || property instanceof ColorProperty;
    }

    public static FloatProperty getFloatProperty(String propertyName) {
        return createProperty(propertyName, float.class);
    }

    public static IIntValueProperty getIntValueProperty(String propertyName) {
        return (IIntValueProperty) createProperty(propertyName, int.class);
    }

    // 获取FloatProperty中的泛型类
    private static @Nullable Class<?> getGenericClass(FloatProperty property) {
        Type t = property.getClass().getGenericSuperclass();
        if (t instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) t;
            Type type = pt.getActualTypeArguments()[0];
            if (type instanceof Class<?>) {
                return (Class<?>) type;
            }
        }
        return null;
    }

    private static @Nullable Class<?> getGenericClass(IIntValueProperty property) {
        Type t = property.getClass().getGenericSuperclass();
        if (t instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) t;
            Type type = pt.getActualTypeArguments()[0];
            if (type instanceof Class<?>) {
                return (Class<?>) type;
            }
        }
        return null;
    }

    private final ValueTargetObject mTargetObj;
    private final boolean mWithoutRealObj;

    private final AtomicInteger mMaxType = new AtomicInteger(1000);

    public ValueTarget(Looper looper) {
        this(looper, null);
    }

    public ValueTarget() {
        this(Looper.myLooper(), null);
    }

    private ValueTarget(Looper looper, Object targetObj) {
        super(looper);
        mWithoutRealObj = targetObj == null;
        mTargetObj = new ValueTargetObject(targetObj == null ? getId() : targetObj);
    }

    public float getValue(String propertyName) {
        if (mTargetObj.containProperty(propertyName)) {
            return (float) mTargetObj.getPropertyValue(propertyName);
        }
        return getValue(getFloatProperty(propertyName));
    }

    public void setValue(String propertyName, float value) {
        if (mTargetObj.containProperty(propertyName)) {
            mTargetObj.setPropertyValue(propertyName, float.class, value);
            return;
        }
        setValue(getFloatProperty(propertyName), value);
    }

    public int getIntValue(String propertyName) {
        if (mTargetObj.containProperty(propertyName)) {
            return (int) mTargetObj.getPropertyValue(propertyName);
        }
        return getIntValue(getIntValueProperty(propertyName));
    }

    public void setIntValue(String propertyName, int value) {
        if (mTargetObj.containProperty(propertyName)) {
            mTargetObj.setPropertyValue(propertyName, int.class, value);
            return;
        }
        setIntValue(getIntValueProperty(propertyName), value);
    }

    @Override
    public void doSetValue(FloatProperty property, float value) {
        if (mWithoutRealObj) {
            mTargetObj.setField(this, property.getName(), float.class, value);
        }
        if (isPredefinedProperty(property)) {
            mTargetObj.setPropertyValue(property.getName(), float.class, value);
        }
        Object realObj = mTargetObj.getRealObject();
        Class<?> genericClass = getGenericClass(property);
        if (realObj != null && realObj.getClass() == genericClass) {
            property.setValue(realObj, value);
            return;
        }
        if (getTargetObject().getClass() == genericClass) {
            property.setValue(getTargetObject(), value);
            return;
        }
        if (this.getClass() == genericClass) {
            property.setValue(this, value);
            return;
        }
        try {
            property.setValue(realObj, value);
            return;
        } catch (Exception e) {
            // catch cast type fail
        }
        try {
            property.setValue(getTargetObject(), value);
            return;
        } catch (Exception e) {
            // catch cast type fail
        }
        try {
            property.setValue(this, value);
        } catch (Exception e) {
            // catch cast type fail
        }
    }

    @Override
    public float getValue(FloatProperty property) {
        Class<?> genericClass = getGenericClass(property);
        Float value = null;
        Object realObj = mTargetObj.getRealObject();
        if (realObj != null && realObj.getClass() == genericClass) {
            value = property.getValue(realObj);
        }
        if (value == null && getTargetObject().getClass() == genericClass) {
            value = property.getValue(getTargetObject());
        }
        if (value == null && this.getClass() == genericClass) {
            value = property.getValue(this);
        }
        if (value == null || value == Float.MAX_VALUE) {
            try {
                value = property.getValue(realObj);
            } catch (Exception e) {
                // catch cast type fail
            }
        }
        if (value == null || value == Float.MAX_VALUE) {
            try {
                value = property.getValue(getTargetObject());
            } catch (Exception e) {
                // catch cast type fail
            }
        }
        if (value == null || value == Float.MAX_VALUE) {
            try {
                value = property.getValue(this);
            } catch (Exception e) {
                // catch cast type fail
            }
        }
        if (value == null || value == Float.MAX_VALUE) {
            Object getResult = null;
            if (mWithoutRealObj) {
                getResult = mTargetObj.getField(this, property.getName(), float.class);
            }
            if (getResult != null) {
                return (float) getResult;
            }
            if (isPredefinedProperty(property)) {
                value = mTargetObj.getPropertyValue(property.getName(), float.class);
            }
        }
        return value == null ? Float.MAX_VALUE : value;
    }

    @Override
    public void doSetIntValue(IIntValueProperty property, int value) {
        if (mWithoutRealObj) {
            mTargetObj.setField(this, property.getName(), int.class, value);
        }
        if (isPredefinedProperty(property)) {
            mTargetObj.setPropertyValue(property.getName(), int.class, value);
        }
        Class<?> genericClass = getGenericClass(property);
        Object realObj = mTargetObj.getRealObject();
        if (realObj != null && realObj.getClass() == genericClass) {
            property.setIntValue(realObj, value);
            return;
        }
        if (getTargetObject().getClass() == genericClass) {
            property.setIntValue(getTargetObject(), value);
            return;
        }
        if (this.getClass() == genericClass) {
            property.setIntValue(this, value);
            return;
        }
        try {
            property.setIntValue(realObj, value);
            return;
        } catch (Exception e) {
            // catch cast type fail
        }
        try {
            property.setIntValue(getTargetObject(), value);
            return;
        } catch (Exception e) {
            // catch cast type fail
        }
        try {
            property.setIntValue(this, value);
        } catch (Exception e) {
            // catch cast type fail
        }
    }

    @Override
    public int getIntValue(IIntValueProperty property) {
        Integer value = null;
        Class<?> genericClass = getGenericClass(property);
        Object realObj = mTargetObj.getRealObject();
        if (realObj != null && realObj.getClass() == genericClass) {
            value = property.getIntValue(realObj);
        }
        if (getTargetObject().getClass() == genericClass) {
            value = property.getIntValue(getTargetObject());
        }
        if (this.getClass() == genericClass) {
            value = property.getIntValue(this);
        }
        if (value == null || value == Integer.MAX_VALUE) {
            try {
                value = property.getIntValue(realObj);
            } catch (Exception e) {
                // catch cast type fail
            }
        }
        if (value == null || value == Integer.MAX_VALUE) {
            try {
                value = property.getIntValue(getTargetObject());
            } catch (Exception e) {
                // catch cast type fail
            }
        }
        if (value == null || value == Integer.MAX_VALUE) {
            try {
                value = property.getIntValue(this);
            } catch (Exception e) {
                // catch cast type fail
            }
        }
        if (value == null || value == Integer.MAX_VALUE) {
            Object getResult = null;
            if (mWithoutRealObj) {
                getResult = mTargetObj.getField(this, property.getName(), int.class);
            }
            if (getResult != null) {
                return (int) getResult;
            }
            if (isPredefinedProperty(property)) {
                value = mTargetObj.getPropertyValue(property.getName(), int.class);
            }
        }
        return value == null ? Integer.MAX_VALUE : value;
    }

    @Override
    public double getDoubleValue(@NonNull FloatProperty property) {
        double doubleValue = Double.MAX_VALUE;
        // 采用属性名获取curValue来防止用户在setTo或者from中设置的数据类型和to中数据类型不一致的情况
        // e.g. setTo(1f).to(30)
        if (property instanceof IntValueProperty) {
            try {
                int value = getIntValue((IIntValueProperty) property);
                if (value != Integer.MAX_VALUE) {
                    doubleValue = value;
                }
            } catch (Exception e) {
                float value = getValue(property);
                if (value != Float.MAX_VALUE) {
                    doubleValue = value;
                }
            }
        } else {
            float value = getValue(property);
            if (value != Float.MAX_VALUE) {
                doubleValue = value;
            }
        }
        if (doubleValue == Double.MAX_VALUE && mTargetObj.containProperty(property.getName())) {
            doubleValue = mTargetObj.getPropertyValue(property.getName());
        }
        return doubleValue;
    }

    /**
     * 通过属性名获取属性对应的速度
     * 该方法会产生额外的对象创建，不建议使用
     * @param propertyName 属性名
     * @return
     */
    @Deprecated
    public double getVelocity(String propertyName) {
        return getVelocity(getFloatProperty(propertyName));
    }

    /**
     * 通过属性名设置属性对应的速度
     * 该方法会产生额外的对象创建，不建议使用
     * @param propertyName 属性名
     * @return
     */
    @Deprecated
    public void setVelocity(String propertyName, double velocity) {
        setVelocity(getFloatProperty(propertyName), velocity);
    }

    @Override
    public float getMinVisibleChange(Object key) {
        if (key instanceof IIntValueProperty && !(key instanceof ColorProperty)) {
            return 1;
        }
        return super.getMinVisibleChange(key);
    }

    @Override
    public boolean isValid() {
        return mTargetObj.isValid();
    }

    @Override
    public Object getTargetObject() {
        return mTargetObj;
    }

    @Override
    public void clean() {
        //
    }

    @Override
    public float getDefaultMinVisible() {
        return DEFAULT_MIN_VALUE;
    }
}

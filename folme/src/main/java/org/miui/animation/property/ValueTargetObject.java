package org.miui.animation.property;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.FieldManager;

/**
 * @hide
 */
public class ValueTargetObject {

    private Object mTempObj;
    private WeakReference<Object> mRef;
    private FieldManager mFieldManager = new FieldManager();
    private Map<String, Object> mValueMap = new ConcurrentHashMap<>();

    public ValueTargetObject(Object o) {
        if (CommonUtils.isBuiltInClass(o.getClass())) {
            mTempObj = o;
        } else {
            mRef = new WeakReference<>(o);
        }
    }

    public boolean isValid() {
        return getRealObject() != null;
    }

    public Object getRealObject() {
        return mRef != null ? mRef.get() : mTempObj;
    }

    public <T> boolean setField(Object obj, String name, Class<T> clz, T value) {
        return mFieldManager.setField(obj, name, clz, value);
    }

    public <T> T getField(Object obj, String name, Class<T> clz) {
        return mFieldManager.getField(obj, name, clz);
    }

    public boolean containProperty(String propertyName) {
        return mValueMap.containsKey(propertyName);
    }

    public double getPropertyValue(String propertyName) {
        Object value = mValueMap.get(propertyName);
        if (value == null) {
            return Double.MAX_VALUE;
        }
        if (value instanceof Integer) {
            return (int) value;
        } else if (value instanceof Float) {
            return (float) value;
        } else if (value instanceof Double) {
            return (double) value;
        }
        return Double.MAX_VALUE;
    }

    public <T> T getPropertyValue(String propertyName, Class<T> clz) {
        Object target = getRealObject();
        if (target == null || mTempObj == target) {
            return (T) mValueMap.get(propertyName);
        }
        T value = (T) mValueMap.get(propertyName);
        return value != null ? value : getField(target, propertyName, clz);
    }

    public <T> void setPropertyValue(String propertyName, Class<T> clz, T value) {
        Object target = getRealObject();
        if (target == null || mTempObj == target) {
            mValueMap.put(propertyName, value);
            return;
        }
        if (mValueMap.containsKey(propertyName)
                || !setField(target, propertyName, clz, value)) {
            mValueMap.put(propertyName, value);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (o.getClass() != getClass()) {
            if (mTempObj != null) return Objects.equals(mTempObj, o);
            else {
                Object refObj = getRealObject();
                if (refObj != null) {
                    return Objects.equals(refObj, o);
                }
            }
            return false;
        } else {
            ValueTargetObject that = (ValueTargetObject) o;
            if (mTempObj != null) {
                return Objects.equals(mTempObj, that.mTempObj);
            }
            return Objects.equals(getRealObject(), that.getRealObject());
        }
    }

    @Override
    public int hashCode() {
        if (mTempObj != null) {
            return mTempObj.hashCode();
        } else {
            Object obj = getRealObject();
            if (obj != null) {
                return obj.hashCode();
            }
        }
        return 0;
    }

    @Override
    public String toString() {
        return "ValueTargetObject@" + hashCode() + "{" + getRealObject() + "}";
    }
}

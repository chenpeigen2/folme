package org.miui.animation.property;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.FieldManager;
import org.miui.animation.utils.GenericClassManager;

/* loaded from: classes2.dex */
public class ValueTargetObject {
    private WeakReference<Object> mRef;
    private Object mTempObj;
    private FieldManager mFieldManager = new FieldManager();
    private GenericClassManager mClassManager = new GenericClassManager();
    private Map<String, Object> mValueMap = new ConcurrentHashMap();

    public ValueTargetObject(Object o) {
        if (CommonUtils.isBuiltInClass(o.getClass())) {
            this.mTempObj = o;
        } else {
            this.mRef = new WeakReference<>(o);
        }
    }

    public boolean isValid() {
        return getRealObject() != null;
    }

    public Object getRealObject() {
        WeakReference<Object> weakReference = this.mRef;
        return weakReference != null ? weakReference.get() : this.mTempObj;
    }

    public <T> boolean setField(Object target, String name, Class<T> clz, T t) {
        return this.mFieldManager.setField(target, name, clz, t);
    }

    public <T> T getField(Object target, String name, Class<T> clz) {
        return (T) this.mFieldManager.getField(target, name, clz);
    }

    public Class<?> getGenericClass(FloatProperty floatProperty) {
        return this.mClassManager.get(floatProperty);
    }

    public Class<?> getGenericClass(IIntValueProperty iIntValueProperty) {
        return this.mClassManager.get(iIntValueProperty);
    }

    public boolean containProperty(String propertyName) {
        return this.mValueMap.containsKey(propertyName);
    }

    public double getPropertyValue(String propertyName) {
        Object obj = this.mValueMap.get(propertyName);
        if (obj == null) {
            return Double.MAX_VALUE;
        }
        if (obj instanceof Integer) {
            return ((Integer) obj).intValue();
        }
        if (obj instanceof Float) {
            return ((Float) obj).floatValue();
        }
        if (obj instanceof Double) {
            return ((Double) obj).doubleValue();
        }
        return Double.MAX_VALUE;
    }

    public <T> T getPropertyValue(String propertyName, Class<T> clz) {
        Object realObject = getRealObject();
        if (realObject == null || this.mTempObj == realObject) {
            return (T) this.mValueMap.get(propertyName);
        }
        T t = (T) this.mValueMap.get(propertyName);
        return t != null ? t : (T) getField(realObject, propertyName, clz);
    }

    public <T> void setPropertyValue(String propertyName, Class<T> clz, T t) {
        Object realObject = getRealObject();
        if (realObject == null || this.mTempObj == realObject) {
            this.mValueMap.put(propertyName, t);
        } else if (this.mValueMap.containsKey(propertyName) || !setField(realObject, propertyName, clz, t)) {
            this.mValueMap.put(propertyName, t);
        }
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        if (o.getClass() != getClass()) {
            Object obj2 = this.mTempObj;
            if (obj2 != null) {
                return Objects.equals(obj2, o);
            }
            Object realObject = getRealObject();
            if (realObject != null) {
                return realObject.equals(o);
            }
            return false;
        }
        ValueTargetObject valueTargetObject = (ValueTargetObject) o;
        Object obj3 = this.mTempObj;
        if (obj3 != null) {
            return Objects.equals(obj3, valueTargetObject.mTempObj);
        }
        return Objects.equals(getRealObject(), valueTargetObject.getRealObject());
    }

    public int hashCode() {
        Object obj = this.mTempObj;
        if (obj != null) {
            return obj.hashCode();
        }
        Object realObject = getRealObject();
        if (realObject != null) {
            return realObject.hashCode();
        }
        return 0;
    }

    public String toString() {
        return "ValueTargetObject@" + hashCode() + "{" + getRealObject() + "}";
    }
}

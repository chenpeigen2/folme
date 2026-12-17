package org.miui.animation.utils;

import android.util.ArrayMap;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * @hide
 */
public class FieldManager {

    static class MethodInfo {
        Method method;
    }

    static class FieldInfo {
        Field field;
    }

    static final String GET = "get";
    static final String SET = "set";

    Map<String, MethodInfo> mMethodMap = new ArrayMap<>();
    Map<String, FieldInfo> mFieldMap = new ArrayMap<>();

    public synchronized <T> T getField(Object obj, String name, Class<T> clz) {
        if (obj == null || name == null || name.length() == 0) {
            return null;
        }
        MethodInfo getter = mMethodMap.get(name);
        if (getter == null) {
            getter = getMethod(obj, getMethodName(name, GET), mMethodMap);
        }
        if (getter.method != null) {
            Object retValue = invokeMethod(obj, getter.method);
            return retToClz(retValue, clz);
        }
        FieldInfo fieldInfo = mFieldMap.get(name);
        if (fieldInfo == null) {
            fieldInfo = getField(obj, name, clz, mFieldMap);
        }
        if (fieldInfo.field != null) {
            return getValueByField(obj, fieldInfo.field);
        }
        return null;
    }

    public synchronized <T> boolean setField(Object obj, String name, Class<T> clz, T value) {
        if (obj == null || name == null || name.length() == 0) {
            return false;
        }
        MethodInfo setter = mMethodMap.get(name);
        if (setter == null) {
            setter = getMethod(obj, getMethodName(name, SET), mMethodMap, clz);
        }
        if (setter.method != null) {
            invokeMethod(obj, setter.method, value);
            return true;
        }
        FieldInfo fieldInfo = mFieldMap.get(name);
        if (fieldInfo == null) {
            fieldInfo = getField(obj, name, clz, mFieldMap);
        }
        if (fieldInfo.field != null) {
            setValueByField(obj, fieldInfo.field, value);
            return true;
        }
        return false;
    }

    static <T> T retToClz(Object retValue, Class<T> clz) {
        if (!(retValue instanceof Number)) {
            return null;
        }
        Number number = (Number) retValue;
        if (clz == Float.class || clz == float.class) {
            return (T) Float.valueOf(number.floatValue());
        } else if (clz == Integer.class || clz == int.class) {
            return (T) Integer.valueOf(number.intValue());
        } else {
            throw new IllegalArgumentException(
                    "getPropertyValue, clz must be float or int instead of " + clz);
        }
    }

    static String getMethodName(String propertyName, String prefix) {
        return prefix + Character.toUpperCase(propertyName.charAt(0)) + propertyName.substring(1);
    }

    static <T> T getValueByField(Object o, Field field) {
        try {
            return (T) field.get(o);
        } catch (Exception e) {
            // can't access field
        }
        return null;
    }

    static <T> void setValueByField(Object o, Field field, T value) {
        try {
            field.set(o, value);
        } catch (Exception e) {
            // can't access field
        }
    }

    static MethodInfo getMethod(Object obj, String name, Map<String, MethodInfo> map,
            Class<?>... parameterClass) {
        MethodInfo info = map.get(name);
        if (info == null) {
            info = new MethodInfo();
            info.method = getMethod(obj, name, parameterClass);
            map.put(name, info);
        }
        return info;
    }

    static Method getMethod(Object o, String name, Class<?>... parameterClass) {
        Method method = null;
        try {
            method = o.getClass().getDeclaredMethod(name, parameterClass);
            method.setAccessible(true);
        } catch (NoSuchMethodException e) {
            try { // get public method from parent class
                method = o.getClass().getMethod(name, parameterClass);
            } catch (NoSuchMethodException e1) {
                // do nothing
            }
        }
        return method;
    }

    static FieldInfo getField(Object obj, String name, Class<?> clz,
            Map<String, FieldInfo> fieldMap) {
        FieldInfo info = fieldMap.get(name);
        if (info == null) {
            info = new FieldInfo();
            info.field = getFieldByType(obj, name, clz);
            fieldMap.put(name, info);
        }
        return info;
    }

    static Field getFieldByType(Object o, String name, Class<?> type) {
        Field field = null;
        try {
            field = o.getClass().getDeclaredField(name);
            field.setAccessible(true);
        } catch (NoSuchFieldException e) {
            try { // get public field from parent class
                field = o.getClass().getField(name);
            } catch (NoSuchFieldException e1) {
                // do nothing
            }
        }
        if (field != null && field.getType() != type) {
            field = null;
        }
        return field;
    }

    static <T> T invokeMethod(Object o, Method method, Object... parameter) {
        if (method != null) {
            try {
                return (T) method.invoke(o, parameter);
            } catch (Exception e) {
                Log.d(CommonUtils.TAG,
                        "ValueProperty.invokeMethod failed, " + method.getName(), e);
            }
        }
        return null;
    }
}

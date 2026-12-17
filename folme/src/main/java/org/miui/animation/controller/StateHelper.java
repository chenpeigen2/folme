package org.miui.animation.controller;

import androidx.annotation.Nullable;

import java.lang.reflect.Array;

import org.miui.animation.IAnimTarget;
import org.miui.animation.ValueTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.property.IntValueProperty;
import org.miui.animation.property.ValueProperty;
import org.miui.animation.utils.EaseManager;

class StateHelper {

    static final ValueProperty DEFAULT_PROPERTY = new ValueProperty("defaultProperty");
    static final IntValueProperty DEFAULT_INT_PROPERTY = new IntValueProperty("defaultIntProperty");

    void parse(IAnimTarget target, AnimState state, AnimConfigLink link, boolean withInit, Object... propertyAndValues) {
        if (propertyAndValues.length == 0) {
            return;
        }
        int i = propertyAndValues[0].equals(state.getTag()) ? 1 : 0;
        int offset = 1;
        while (i < propertyAndValues.length) {
            offset = 1;
            Object key = propertyAndValues[i];
            Object initValue = null;
            if (withInit) {
                initValue = i + offset < propertyAndValues.length ? propertyAndValues[i + offset] : null;
                if (key instanceof String && initValue instanceof String) {
                    i++;
                    continue;
                }
                offset ++;
            }
            Object value = i + offset < propertyAndValues.length ? propertyAndValues[i + offset] : null;
            if (key instanceof String && value instanceof String) {
               i++;
               continue;
            }
            i = setPropertyAndValue(target, state, link, key, initValue, value, i, propertyAndValues);
        }
    }

    private int setPropertyAndValue(IAnimTarget target, AnimState state, AnimConfigLink link,
                                    Object key, @Nullable Object initValue, Object value,
                                    int idx, Object... propertyAndValues) {
        FloatProperty property;
        int delta = 0;
        if (!checkAndSetAnimConfig(link, key)
                && (property = getProperty(target, key, value)) != null) {
            idx = isDefaultProperty(property) ? idx : idx + 1;
            delta = addProperty(target, state, property, idx, initValue != null, propertyAndValues);
        }
        return delta > 0 ? idx + delta : idx + 1;
    }

    private boolean isDefaultProperty(FloatProperty property) {
        return property == DEFAULT_PROPERTY || property == DEFAULT_INT_PROPERTY;
    }

    private boolean checkAndSetAnimConfig(AnimConfigLink link, Object obj) {
        if (obj instanceof TransitionListener || obj instanceof EaseManager.EaseStyle) {
            setTempConfig(link.getHead(), obj);
            return true;
        } else if (obj.getClass().isArray()) {
            boolean ret = false;
            for (int i = 0, n = Array.getLength(obj); i < n; i++) {
                Object element = Array.get(obj, i);
                ret = addConfigToLink(link, element) || ret;
            }
            return ret;
        } else {
            return addConfigToLink(link, obj);
        }
    }

    private void setTempConfig(AnimConfig config, Object setObj) {
        if (setObj instanceof TransitionListener) {
            config.addListeners((TransitionListener) setObj);
        } else if (setObj instanceof EaseManager.EaseStyle) {
            config.setEase((EaseManager.EaseStyle) setObj);
        }
    }

    private boolean addConfigToLink(AnimConfigLink link, Object obj) {
        if (obj instanceof AnimConfig) {
            link.add((AnimConfig) obj);
            return true;
        } else if (obj instanceof AnimConfigLink) {
            link.add((AnimConfigLink) obj);
        }
        return false;
    }

    private FloatProperty getProperty(IAnimTarget target, Object key, Object value) {
        FloatProperty property = null;
        if (key instanceof FloatProperty) {
            property = (FloatProperty) key;
        } else if (key instanceof String && target instanceof ValueTarget) {
            Class<?> valueClass = value != null ? value.getClass() : null;
            property = ((ValueTarget) target).createProperty((String) key, valueClass);
        } else if (key instanceof Float) {
            property = DEFAULT_PROPERTY;
//        } else if (key instanceof Integer) {
//            property = target.getProperty((int) key);
//            if (property == null) {
//                property = DEFAULT_INT_PROPERTY;
//            }
        }
        return property;
    }

    private int addProperty(IAnimTarget target, AnimState state, FloatProperty property, int index,
                            boolean withInit,
                            Object... propertyAndValues) {
        int delta = 0;
        int argOffset = 0;
        Object initValue;
        Object value;
        if (property != null) {
            if (withInit) {
                initValue = getPropertyValue(index, propertyAndValues);
                if (initValue != null) {
                    argOffset++;
                    delta++;
                }
            } else {
                initValue = null;
            }
            value = getPropertyValue(index + argOffset, propertyAndValues);
            if (value != null && addPropertyValues(state, property, initValue, value)) {
                argOffset++;
                delta++;
                if (setInitVelocity(target, property, index + argOffset, propertyAndValues)) {
                    delta++;
                }
            }
        }
        return delta;
    }

    private Object getPropertyValue(int index, Object... propertyAndValues) {
        return index < propertyAndValues.length ? propertyAndValues[index] : null;
    }

    private boolean setInitVelocity(IAnimTarget target, FloatProperty property,
                                    int index, Object... propertyAndValues) {
        if (index >= propertyAndValues.length) {
            return false;
        }
        Object secondArg = propertyAndValues[index];
        if (secondArg instanceof Float) {
            target.setVelocity(property, (float) secondArg);
            return true;
        }
        return false;
    }

    private boolean addPropertyValues(AnimState state, FloatProperty property, @Nullable Object initValue, Object value) {
        boolean isInt = value instanceof Integer;
        if (isInt || value instanceof Float || value instanceof Double) {
            if (property instanceof IIntValueProperty) {
                if (initValue != null) {
                    state.addWithInit(property, toInt(initValue, isInt), toInt(value, isInt));
                } else {
                    state.add(property, toInt(value, isInt));
                }
            } else {
                if (initValue != null) {
                    state.addWithInit(property, toFloat(initValue, isInt), toFloat(value, isInt));
                } else {
                    state.add(property, toFloat(value, isInt));
                }
            }
            return true;
        }
        return false;
    }

    private int toInt(Object value, boolean isInt) {
        return isInt ? (int) value : (int)(((Float) value).floatValue());
    }

    private float toFloat(Object value, boolean isInt) {
        return isInt ? (float)((Integer) value) : (float) value;
    }
}

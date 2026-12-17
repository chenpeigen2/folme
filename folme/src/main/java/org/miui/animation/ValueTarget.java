package org.miui.animation;

import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.concurrent.atomic.AtomicInteger;
import org.miui.animation.Folme;
import org.miui.animation.property.ColorProperty;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.property.IntValueProperty;
import org.miui.animation.property.ValueProperty;
import org.miui.animation.property.ValueTargetObject;
import org.miui.animation.property.ViewProperty;

/* loaded from: C:\Users\peigen1.chen\.gemini\antigravity-cli\brain\10a6833f-7b0e-4b3c-b709-a2ee2ef15592\scratch\dex\classes2.dex */
public class ValueTarget extends IAnimTarget implements FolmeObject {
    private static final float DEFAULT_MIN_VALUE = 0.002f;
    static ITargetCreator sCreator = new ITargetCreator() { // from class: org.miui.animation.ValueTarget.1
        @Override // org.miui.animation.ITargetCreator
        public IAnimTarget createTarget(Object targetObject) {
            return new ValueTarget(Looper.myLooper(), targetObject);
        }
    };

    @Nullable
    private Folme.ObjectFolmeImpl mCoreAnimator;
    private final AtomicInteger mMaxType;
    private final ValueTargetObject mTargetObj;
    private final boolean mWithoutRealObj;

    @Override // org.miui.animation.IAnimTarget
    public float getDefaultMinVisible() {
        return 0.002f;
    }

    public static FloatProperty createProperty(String name, Class<?> valueClass) {
        if (valueClass == Integer.TYPE || valueClass == Integer.class) {
            return new IntValueProperty(name);
        }
        return new ValueProperty(name);
    }

    private static boolean isPredefinedProperty(Object property) {
        return (property instanceof ValueProperty) || (property instanceof ViewProperty) || (property instanceof ColorProperty);
    }

    public static FloatProperty getFloatProperty(String propertyName) {
        return createProperty(propertyName, Float.TYPE);
    }

    public static IIntValueProperty getIntValueProperty(String propertyName) {
        return (IIntValueProperty) createProperty(propertyName, Integer.TYPE);
    }

    public ValueTarget(Looper looper) {
        this(looper, null);
    }

    public ValueTarget() {
        this(Looper.myLooper(), null);
    }

    private ValueTarget(Looper looper, Object targetObj) {
        super(looper);
        this.mMaxType = new AtomicInteger(1000);
        this.mWithoutRealObj = targetObj == null;
        this.mTargetObj = new ValueTargetObject(targetObj == null ? Integer.valueOf(getId()) : targetObj);
    }

    public float getValue(String propertyName) {
        if (this.mTargetObj.containProperty(propertyName)) {
            return (float) this.mTargetObj.getPropertyValue(propertyName);
        }
        return getValue(getFloatProperty(propertyName));
    }

    public void setValue(String propertyName, float value) {
        if (this.mTargetObj.containProperty(propertyName)) {
            this.mTargetObj.setPropertyValue(propertyName, Float.TYPE, Float.valueOf(value));
            return;
        }
        setValue(getFloatProperty(propertyName), value);
    }

    public int getIntValue(String propertyName) {
        if (this.mTargetObj.containProperty(propertyName)) {
            return (int) this.mTargetObj.getPropertyValue(propertyName);
        }
        return getIntValue(getIntValueProperty(propertyName));
    }

    public void setIntValue(String propertyName, int value) {
        if (this.mTargetObj.containProperty(propertyName)) {
            this.mTargetObj.setPropertyValue(propertyName, Integer.TYPE, Integer.valueOf(value));
            return;
        }
        setIntValue(getIntValueProperty(propertyName), value);
    }

    @Override // org.miui.animation.IAnimTarget
    public void doSetValue(FloatProperty floatProperty, float value) {
        boolean z = this.mWithoutRealObj;
        Class cls = Float.TYPE;
        if (z) {
            this.mTargetObj.setField(this, floatProperty.getName(), cls, Float.valueOf(value));
        }
        if (isPredefinedProperty(floatProperty)) {
            this.mTargetObj.setPropertyValue(floatProperty.getName(), cls, Float.valueOf(value));
        }
        Object realObject = this.mTargetObj.getRealObject();
        Class<?> genericClass = this.mTargetObj.getGenericClass(floatProperty);
        if (realObject != null && realObject.getClass() == genericClass) {
            floatProperty.setValue(realObject, value);
            return;
        }
        if (getTargetObject().getClass() == genericClass) {
            floatProperty.setValue(getTargetObject(), value);
            return;
        }
        if (getClass() == genericClass) {
            floatProperty.setValue(this, value);
            return;
        }
        if (realObject != null) {
            try {
                floatProperty.setValue(realObject, value);
                return;
            } catch (Exception unused) {
            }
        }
        try {
            try {
                floatProperty.setValue(getTargetObject(), value);
            } catch (Exception unused2) {
            }
        } catch (Exception unused3) {
            floatProperty.setValue(this, value);
        }
    }

    @Override // org.miui.animation.IAnimTarget
    public float getValue(FloatProperty floatProperty) {
        Class<?> genericClass = this.mTargetObj.getGenericClass(floatProperty);
        Object realObject = this.mTargetObj.getRealObject();
        Float fValueOf = (realObject == null || realObject.getClass() != genericClass) ? null : Float.valueOf(floatProperty.getValue(realObject));
        if (fValueOf == null && getTargetObject().getClass() == genericClass) {
            fValueOf = Float.valueOf(floatProperty.getValue(getTargetObject()));
        }
        if (fValueOf == null && getClass() == genericClass) {
            fValueOf = Float.valueOf(floatProperty.getValue(this));
        }
        if (fValueOf == null || fValueOf.floatValue() == Float.MAX_VALUE) {
            try {
                fValueOf = Float.valueOf(floatProperty.getValue(realObject));
            } catch (Exception unused) {
            }
        }
        if (fValueOf == null || fValueOf.floatValue() == Float.MAX_VALUE) {
            try {
                fValueOf = Float.valueOf(floatProperty.getValue(getTargetObject()));
            } catch (Exception unused2) {
            }
        }
        if (fValueOf == null || fValueOf.floatValue() == Float.MAX_VALUE) {
            try {
                fValueOf = Float.valueOf(floatProperty.getValue(this));
            } catch (Exception unused3) {
            }
        }
        if (fValueOf == null || fValueOf.floatValue() == Float.MAX_VALUE) {
            boolean z = this.mWithoutRealObj;
            Class cls = Float.TYPE;
            Object field = z ? this.mTargetObj.getField(this, floatProperty.getName(), cls) : null;
            if (field != null) {
                return ((Float) field).floatValue();
            }
            if (isPredefinedProperty(floatProperty)) {
                fValueOf = (Float) this.mTargetObj.getPropertyValue(floatProperty.getName(), cls);
            }
        }
        if (fValueOf == null) {
            return Float.MAX_VALUE;
        }
        return fValueOf.floatValue();
    }

    @Override // org.miui.animation.IAnimTarget
    public void doSetIntValue(IIntValueProperty iIntValueProperty, int value) {
        boolean z = this.mWithoutRealObj;
        Class cls = Integer.TYPE;
        if (z) {
            this.mTargetObj.setField(this, iIntValueProperty.getName(), cls, Integer.valueOf(value));
        }
        if (isPredefinedProperty(iIntValueProperty)) {
            this.mTargetObj.setPropertyValue(iIntValueProperty.getName(), cls, Integer.valueOf(value));
        }
        Class<?> genericClass = this.mTargetObj.getGenericClass(iIntValueProperty);
        Object realObject = this.mTargetObj.getRealObject();
        if (realObject != null && realObject.getClass() == genericClass) {
            iIntValueProperty.setIntValue(realObject, value);
            return;
        }
        if (getTargetObject().getClass() == genericClass) {
            iIntValueProperty.setIntValue(getTargetObject(), value);
            return;
        }
        if (getClass() == genericClass) {
            iIntValueProperty.setIntValue(this, value);
            return;
        }
        try {
            try {
                try {
                    iIntValueProperty.setIntValue(realObject, value);
                } catch (Exception unused) {
                    iIntValueProperty.setIntValue(getTargetObject(), value);
                }
            } catch (Exception unused2) {
            }
        } catch (Exception unused3) {
            iIntValueProperty.setIntValue(this, value);
        }
    }

    @Override // org.miui.animation.IAnimTarget
    public int getIntValue(IIntValueProperty iIntValueProperty) {
        Class<?> genericClass = this.mTargetObj.getGenericClass(iIntValueProperty);
        Object realObject = this.mTargetObj.getRealObject();
        Integer numValueOf = (realObject == null || realObject.getClass() != genericClass) ? null : Integer.valueOf(iIntValueProperty.getIntValue(realObject));
        if (getTargetObject().getClass() == genericClass) {
            numValueOf = Integer.valueOf(iIntValueProperty.getIntValue(getTargetObject()));
        }
        if (getClass() == genericClass) {
            numValueOf = Integer.valueOf(iIntValueProperty.getIntValue(this));
        }
        if (numValueOf == null || numValueOf.intValue() == Integer.MAX_VALUE) {
            try {
                numValueOf = Integer.valueOf(iIntValueProperty.getIntValue(realObject));
            } catch (Exception unused) {
            }
        }
        if (numValueOf == null || numValueOf.intValue() == Integer.MAX_VALUE) {
            try {
                numValueOf = Integer.valueOf(iIntValueProperty.getIntValue(getTargetObject()));
            } catch (Exception unused2) {
            }
        }
        if (numValueOf == null || numValueOf.intValue() == Integer.MAX_VALUE) {
            try {
                numValueOf = Integer.valueOf(iIntValueProperty.getIntValue(this));
            } catch (Exception unused3) {
            }
        }
        if (numValueOf == null || numValueOf.intValue() == Integer.MAX_VALUE) {
            boolean z = this.mWithoutRealObj;
            Class cls = Integer.TYPE;
            Object field = z ? this.mTargetObj.getField(this, iIntValueProperty.getName(), cls) : null;
            if (field != null) {
                return ((Integer) field).intValue();
            }
            if (isPredefinedProperty(iIntValueProperty)) {
                numValueOf = (Integer) this.mTargetObj.getPropertyValue(iIntValueProperty.getName(), cls);
            }
        }
        if (numValueOf == null) {
            return Integer.MAX_VALUE;
        }
        return numValueOf.intValue();
    }

    @Override // org.miui.animation.IAnimTarget
    public double getDoubleValue(@NonNull FloatProperty property) {
        double doubleValue = Double.MAX_VALUE;
        if (property instanceof IIntValueProperty) {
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
        if (doubleValue == Double.MAX_VALUE && this.mTargetObj.containProperty(property.getName())) {
            doubleValue = this.mTargetObj.getPropertyValue(property.getName());
        }
        return doubleValue;
    }

    @Override // org.miui.animation.IAnimTarget
    @Deprecated
    public double getVelocity(String propertyName) {
        return getVelocity(getFloatProperty(propertyName));
    }

    @Override // org.miui.animation.IAnimTarget
    @Deprecated
    public void setVelocity(String propertyName, double velocity) {
        setVelocity(getFloatProperty(propertyName), velocity);
    }

    @Override // org.miui.animation.IAnimTarget
    public float getMinVisibleChange(Object key) {
        if (!(key instanceof IIntValueProperty) || (key instanceof ColorProperty)) {
            return super.getMinVisibleChange(key);
        }
        return 1.0f;
    }

    @Override // org.miui.animation.IAnimTarget
    public boolean isValid() {
        ValueTargetObject valueTargetObject = this.mTargetObj;
        if (valueTargetObject == null) {
            return false;
        }
        return valueTargetObject.isValid();
    }

    @Override // org.miui.animation.IAnimTarget
    public Object getTargetObject() {
        return this.mTargetObj;
    }

    @Override // org.miui.animation.IAnimTarget
    public void clean() {
        if (isAnimRunning(new FloatProperty[0])) {
            cancelRunningAnim();
        }
        this.animManager.clear();
        getNotifier().removeListeners();
    }

    @Override // org.miui.animation.FolmeObject
    public void setFolmeImpl(@NonNull Folme.ObjectFolmeImpl objectFolmeImpl) {
        this.mCoreAnimator = objectFolmeImpl;
    }

    @Override // org.miui.animation.FolmeObject
    public Folme.ObjectFolmeImpl folme() {
        return this.mCoreAnimator;
    }
}

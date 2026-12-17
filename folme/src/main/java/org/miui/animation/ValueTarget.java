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
    public static final /* synthetic */ int $r8$clinit = 0;
    private static final float DEFAULT_MIN_VALUE = 0.002f;
    static ITargetCreator sCreator = new ITargetCreator() { // from class: org.miui.animation.ValueTarget.1
        @Override // org.miui.animation.ITargetCreator
        public IAnimTarget createTarget(Object obj) {
            return new ValueTarget(Looper.myLooper(), obj);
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

    public static FloatProperty createProperty(String str, Class<?> cls) {
        if (cls == Integer.TYPE || cls == Integer.class) {
            return new IntValueProperty(str);
        }
        return new ValueProperty(str);
    }

    private static boolean isPredefinedProperty(Object obj) {
        return (obj instanceof ValueProperty) || (obj instanceof ViewProperty) || (obj instanceof ColorProperty);
    }

    public static FloatProperty getFloatProperty(String str) {
        return createProperty(str, Float.TYPE);
    }

    public static IIntValueProperty getIntValueProperty(String str) {
        return (IIntValueProperty) createProperty(str, Integer.TYPE);
    }

    public ValueTarget(Looper looper) {
        this(looper, null);
    }

    public ValueTarget() {
        this(Looper.myLooper(), null);
    }

    private ValueTarget(Looper looper, Object obj) {
        super(looper);
        this.mMaxType = new AtomicInteger(1000);
        this.mWithoutRealObj = obj == null;
        this.mTargetObj = new ValueTargetObject(obj == null ? Integer.valueOf(getId()) : obj);
    }

    public float getValue(String str) {
        if (this.mTargetObj.containProperty(str)) {
            return (float) this.mTargetObj.getPropertyValue(str);
        }
        return getValue(getFloatProperty(str));
    }

    public void setValue(String str, float f) {
        if (this.mTargetObj.containProperty(str)) {
            this.mTargetObj.setPropertyValue(str, Float.TYPE, Float.valueOf(f));
            return;
        }
        setValue(getFloatProperty(str), f);
    }

    public int getIntValue(String str) {
        if (this.mTargetObj.containProperty(str)) {
            return (int) this.mTargetObj.getPropertyValue(str);
        }
        return getIntValue(getIntValueProperty(str));
    }

    public void setIntValue(String str, int i) {
        if (this.mTargetObj.containProperty(str)) {
            this.mTargetObj.setPropertyValue(str, Integer.TYPE, Integer.valueOf(i));
            return;
        }
        setIntValue(getIntValueProperty(str), i);
    }

    @Override // org.miui.animation.IAnimTarget
    public void doSetValue(FloatProperty floatProperty, float f) {
        boolean z = this.mWithoutRealObj;
        Class cls = Float.TYPE;
        if (z) {
            this.mTargetObj.setField(this, floatProperty.getName(), cls, Float.valueOf(f));
        }
        if (isPredefinedProperty(floatProperty)) {
            this.mTargetObj.setPropertyValue(floatProperty.getName(), cls, Float.valueOf(f));
        }
        Object realObject = this.mTargetObj.getRealObject();
        Class<?> genericClass = this.mTargetObj.getGenericClass(floatProperty);
        if (realObject != null && realObject.getClass() == genericClass) {
            floatProperty.setValue(realObject, f);
            return;
        }
        if (getTargetObject().getClass() == genericClass) {
            floatProperty.setValue(getTargetObject(), f);
            return;
        }
        if (getClass() == genericClass) {
            floatProperty.setValue(this, f);
            return;
        }
        if (realObject != null) {
            try {
                floatProperty.setValue(realObject, f);
                return;
            } catch (Exception unused) {
            }
        }
        try {
            try {
                floatProperty.setValue(getTargetObject(), f);
            } catch (Exception unused2) {
            }
        } catch (Exception unused3) {
            floatProperty.setValue(this, f);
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
    public void doSetIntValue(IIntValueProperty iIntValueProperty, int i) {
        boolean z = this.mWithoutRealObj;
        Class cls = Integer.TYPE;
        if (z) {
            this.mTargetObj.setField(this, iIntValueProperty.getName(), cls, Integer.valueOf(i));
        }
        if (isPredefinedProperty(iIntValueProperty)) {
            this.mTargetObj.setPropertyValue(iIntValueProperty.getName(), cls, Integer.valueOf(i));
        }
        Class<?> genericClass = this.mTargetObj.getGenericClass(iIntValueProperty);
        Object realObject = this.mTargetObj.getRealObject();
        if (realObject != null && realObject.getClass() == genericClass) {
            iIntValueProperty.setIntValue(realObject, i);
            return;
        }
        if (getTargetObject().getClass() == genericClass) {
            iIntValueProperty.setIntValue(getTargetObject(), i);
            return;
        }
        if (getClass() == genericClass) {
            iIntValueProperty.setIntValue(this, i);
            return;
        }
        try {
            try {
                try {
                    iIntValueProperty.setIntValue(realObject, i);
                } catch (Exception unused) {
                    iIntValueProperty.setIntValue(getTargetObject(), i);
                }
            } catch (Exception unused2) {
            }
        } catch (Exception unused3) {
            iIntValueProperty.setIntValue(this, i);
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
    public double getVelocity(String str) {
        return getVelocity(getFloatProperty(str));
    }

    @Override // org.miui.animation.IAnimTarget
    @Deprecated
    public void setVelocity(String str, double d) {
        setVelocity(getFloatProperty(str), d);
    }

    @Override // org.miui.animation.IAnimTarget
    public float getMinVisibleChange(Object obj) {
        if (!(obj instanceof IIntValueProperty) || (obj instanceof ColorProperty)) {
            return super.getMinVisibleChange(obj);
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

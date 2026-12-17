package org.miui.animation.controller;

import android.util.Log;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.miui.animation.FolmeFactory;
import org.miui.animation.IAnimTarget;
import org.miui.animation.ViewTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.internal.AnimValueUtils;
import org.miui.animation.internal.DesignReview;
import org.miui.animation.internal.FolmeEngine;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.ColorProperty;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IIntValueProperty;
import org.miui.animation.property.ISpecificProperty;
import org.miui.animation.property.IntValueProperty;
import org.miui.animation.property.ValueProperty;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.ObjectPool;

/* loaded from: classes2.dex */
public class AnimState implements DesignReview {
    public static final long FLAG_IN_TOUCH = 4;
    public static final long FLAG_PARALLEL = 2;
    public static final long FLAG_QUEUE = 1;
    private static final int STEP = 100;
    private static final String TAG = "TAG_";
    public static final int VIEW_POS = 1000100;
    public static final int VIEW_SIZE = 1000000;
    private static final AtomicInteger sId = new AtomicInteger();
    public long flags;

    @Nullable
    private volatile String mAlias;
    private final AnimConfig mConfig;
    private final Map<Object, Double> mInitMap;
    private final Map<Object, Double> mMap;
    private volatile Object mTag;
    public final boolean needDuplicate;
    IntValueProperty tempIntValueProperty;
    ValueProperty tempValueProperty;

    public static void alignState(AnimState animState, Collection<UpdateInfo> collection) {
        List arrayList;
        for (UpdateInfo updateInfo : collection) {
            if (!animState.contains(updateInfo.property)) {
                if (updateInfo.useInt) {
                    animState.add(updateInfo.property, (int) updateInfo.animInfo.startValue);
                } else {
                    animState.add(updateInfo.property, (float) updateInfo.animInfo.startValue);
                }
            }
        }
        FolmeEngine engine = FolmeFactory.getEngine();
        ObjectPool objPool = engine != null ? engine.getObjPool() : null;
        if (objPool != null) {
            arrayList = (List) ObjectPool.acquire(objPool, ArrayList.class, new Object[0]);
        } else {
            arrayList = new ArrayList();
        }
        collectKeysToRemove(animState, collection, arrayList);
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            animState.remove(it.next());
        }
        if (objPool != null) {
            ObjectPool.release(objPool, arrayList);
        }
    }

    private static void collectKeysToRemove(AnimState animState, Collection<UpdateInfo> collection, List<Object> list) {
        UpdateInfo updateInfoFindByName;
        for (Object obj : animState.keySet()) {
            if (obj instanceof FloatProperty) {
                updateInfoFindByName = UpdateInfo.findBy(collection, (FloatProperty) obj);
            } else {
                updateInfoFindByName = UpdateInfo.findByName(collection, (String) obj);
            }
            if (updateInfoFindByName == null) {
                list.add(obj);
            }
        }
    }

    public AnimState() {
        this(null, null, false);
    }

    public AnimState(Object t) {
        this(t, null, false);
    }

    public AnimState(Object t, String alias) {
        this(t, alias, false);
    }

    public AnimState(Object t, boolean duplicate) {
        this.tempValueProperty = new ValueProperty("");
        this.tempIntValueProperty = new IntValueProperty("");
        this.mConfig = new AnimConfig();
        this.mInitMap = new ConcurrentHashMap();
        this.mMap = new ConcurrentHashMap();
        setTag(t);
        if (t instanceof String) {
            setAlias((String) t);
        }
        this.needDuplicate = duplicate;
    }

    public AnimState(Object t, String alias, boolean duplicate) {
        this.tempValueProperty = new ValueProperty("");
        this.tempIntValueProperty = new IntValueProperty("");
        this.mConfig = new AnimConfig();
        this.mInitMap = new ConcurrentHashMap();
        this.mMap = new ConcurrentHashMap();
        setTag(t);
        if (alias == null) {
            if (t instanceof String) {
                setAlias((String) t);
            }
        } else {
            setAlias(alias);
        }
        this.needDuplicate = duplicate;
    }

    public final void setTag(Object tag) {
        if (tag == null) {
            tag = "TAG_" + sId.incrementAndGet();
        }
        this.mTag = tag;
    }

    public final AnimState setAlias(String animAlias) {
        this.mAlias = animAlias;
        return this;
    }

    public void clear() {
        this.mConfig.clear();
        this.mInitMap.clear();
        this.mMap.clear();
    }

    public void set(AnimState animState) {
        if (animState == null) {
            return;
        }
        setTag(animState.mTag);
        append(animState);
    }

    private void append(AnimState animState) {
        this.mConfig.copy(animState.mConfig);
        this.mInitMap.clear();
        this.mInitMap.putAll(animState.mInitMap);
        this.mMap.clear();
        this.mMap.putAll(animState.mMap);
    }

    public Object getTag() {
        return this.mTag;
    }

    @Nullable
    public String getAlias() {
        return this.mAlias;
    }

    public AnimState add(String name, float value) {
        return add(name, value, (long[]) null);
    }

    public AnimState add(String name, float value, long... flags) {
        if (flags != null && flags.length > 0) {
            setConfigFlag(name, flags[0]);
        }
        return add((Object) name, (double) value);
    }

    public AnimState add(String name, int value) {
        return add(name, value, (long[]) null);
    }

    public AnimState add(String name, int value, long... flags) {
        if (flags != null && flags.length > 0) {
            setConfigFlag(name, 4 | flags[0]);
        } else {
            setConfigFlag(name, 4 | getConfigFlags(name));
        }
        return add((Object) name, (double) value);
    }

    public AnimState add(ViewProperty viewProperty, float value, long... flags) {
        return add((FloatProperty) viewProperty, value, flags);
    }

    public AnimState add(ViewProperty viewProperty, int value, long... flags) {
        return add((FloatProperty) viewProperty, value, flags);
    }

    public AnimState add(FloatProperty floatProperty, float value, long... flags) {
        if (flags != null && flags.length > 0) {
            setConfigFlag(floatProperty, flags[0]);
        }
        return add((Object) floatProperty, (double) value);
    }

    public AnimState add(FloatProperty floatProperty, int value, long... flags) {
        if (flags != null && flags.length > 0) {
            setConfigFlag(floatProperty, 4 | flags[0]);
        } else {
            setConfigFlag(floatProperty, 4 | getConfigFlags(floatProperty));
        }
        return add((Object) floatProperty, (double) value);
    }

    public AnimState add(Object target, double value2) {
        if (Double.isNaN(value2)) {
            Log.w("miuix_anim", "warning! the add value is NaN, will not add to AnimState. key: " + target + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        if (Double.isInfinite(value2)) {
            Log.w("miuix_anim", "warning! the add value is Infinite, will not add to AnimState. key: " + target + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        if (removeInitMapValue(target)) {
            setConfigFlag(target, getConfigFlags(target) & (-9));
        }
        setMapValue(target, value2);
        return this;
    }

    public AnimState addWithInit(String name, float value, float value2) {
        return addWithInit(name, value, value2, (long[]) null);
    }

    public AnimState addWithInit(String name, float initValue, float value, long... flags) {
        if (flags != null && flags.length > 0) {
            setConfigFlag(name, flags[0]);
        }
        return addWithInit((Object) name, (double) initValue, (double) value);
    }

    public AnimState addWithInit(String name, int value, int value2) {
        return addWithInit(name, value, value2, (long[]) null);
    }

    public AnimState addWithInit(String name, int initValue, int value, long... flags) {
        if (flags != null && flags.length > 0) {
            setConfigFlag(name, 4 | flags[0]);
        } else {
            setConfigFlag(name, 4 | getConfigFlags(name));
        }
        return addWithInit((Object) name, (double) initValue, (double) value);
    }

    public AnimState addWithInit(ViewProperty viewProperty, float initValue, float value, long... flags) {
        return addWithInit((FloatProperty) viewProperty, initValue, value, flags);
    }

    public AnimState addWithInit(ViewProperty viewProperty, int initValue, int value, long... flags) {
        return addWithInit((FloatProperty) viewProperty, initValue, value, flags);
    }

    public AnimState addWithInit(FloatProperty floatProperty, float initValue, float value, long... flags) {
        if (flags != null && flags.length > 0) {
            setConfigFlag(floatProperty, flags[0]);
        }
        return addWithInit((Object) floatProperty, (double) initValue, (double) value);
    }

    public AnimState addWithInit(FloatProperty floatProperty, int initValue, int value, long... flags) {
        if (flags != null && flags.length > 0) {
            setConfigFlag(floatProperty, 4 | flags[0]);
        } else {
            setConfigFlag(floatProperty, 4 | getConfigFlags(floatProperty));
        }
        return addWithInit((Object) floatProperty, (double) initValue, (double) value);
    }

    public AnimState addWithInit(Object target, double value2, double value3) {
        if (Double.isNaN(value2)) {
            Log.w("miuix_anim", "warning! the add initValue is NaN, will not add to AnimState. key: " + target + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        if (Double.isInfinite(value2)) {
            Log.w("miuix_anim", "warning! the add initValue is Infinite, will not add to AnimState. key: " + target + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        if (Double.isNaN(value3)) {
            Log.w("miuix_anim", "warning! the add value is NaN, will not add to AnimState. key: " + target + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        if (Double.isInfinite(value3)) {
            Log.w("miuix_anim", "warning! the add value is Infinite, will not add to AnimState. key: " + target + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        setConfigFlag(target, getConfigFlags(target) | 8);
        setInitMapValue(target, value2);
        setMapValue(target, value3);
        return this;
    }

    public void setConfigFlag(Object key, long flag) {
        this.mConfig.queryAndCreateSpecial(key instanceof FloatProperty ? ((FloatProperty) key).getName() : (String) key).flags = flag;
    }

    public boolean contains(Object property) {
        if (property == null) {
            return false;
        }
        if (this.mMap.containsKey(property)) {
            return true;
        }
        if (property instanceof FloatProperty) {
            return this.mMap.containsKey(((FloatProperty) property).getName());
        }
        return false;
    }

    public boolean isEmpty() {
        return this.mMap.isEmpty();
    }

    public Set<Object> keySet() {
        return this.mMap.keySet();
    }

    public int getInt(IIntValueProperty iIntValueProperty) {
        Double mapValue = getMapValue(iIntValueProperty);
        if (mapValue != null) {
            return mapValue.intValue();
        }
        return Integer.MAX_VALUE;
    }

    public int getInt(String name) {
        return getInt(new IntValueProperty(name));
    }

    public float getFloat(FloatProperty floatProperty) {
        Double mapValue = getMapValue(floatProperty);
        if (mapValue != null) {
            return mapValue.floatValue();
        }
        return Float.MAX_VALUE;
    }

    public float getFloat(String name) {
        Double mapValue = getMapValue(name);
        if (mapValue != null) {
            return mapValue.floatValue();
        }
        return Float.MAX_VALUE;
    }

    public double get(IAnimTarget iAnimTarget, FloatProperty floatProperty) {
        Double mapValue = getMapValue(floatProperty);
        if (mapValue != null) {
            return getProperValue(iAnimTarget, floatProperty, mapValue.doubleValue());
        }
        return Double.MAX_VALUE;
    }

    public double getInit(IAnimTarget iAnimTarget, FloatProperty floatProperty) {
        Double initMapValue = getInitMapValue(floatProperty);
        if (initMapValue != null) {
            return initMapValue.doubleValue();
        }
        return Double.MAX_VALUE;
    }

    private Double getInitMapValue(Object key) {
        Double d = this.mInitMap.get(key);
        return (d == null && (key instanceof FloatProperty)) ? this.mInitMap.get(((FloatProperty) key).getName()) : d;
    }

    private void setInitMapValue(Object key, double value) {
        if (key instanceof FloatProperty) {
            FloatProperty floatProperty = (FloatProperty) key;
            if (this.mInitMap.containsKey(floatProperty.getName())) {
                this.mInitMap.put(floatProperty.getName(), Double.valueOf(value));
                return;
            }
        }
        this.mInitMap.put(key, Double.valueOf(value));
    }

    private boolean removeInitMapValue(Object key) {
        if (key instanceof FloatProperty) {
            FloatProperty floatProperty = (FloatProperty) key;
            if (this.mInitMap.containsKey(floatProperty.getName())) {
                this.mInitMap.remove(floatProperty.getName());
                return true;
            }
        }
        if (!this.mInitMap.containsKey(key)) {
            return false;
        }
        this.mInitMap.remove(key);
        return true;
    }

    private Double getMapValue(Object key) {
        Double d = this.mMap.get(key);
        return (d == null && (key instanceof FloatProperty)) ? this.mMap.get(((FloatProperty) key).getName()) : d;
    }

    private void setMapValue(Object key, double value) {
        if (key instanceof FloatProperty) {
            FloatProperty floatProperty = (FloatProperty) key;
            if (this.mMap.containsKey(floatProperty.getName())) {
                this.mMap.put(floatProperty.getName(), Double.valueOf(value));
                return;
            }
        }
        this.mMap.put(key, Double.valueOf(value));
    }

    private double getProperValue(IAnimTarget iAnimTarget, FloatProperty floatProperty, double d) {
        long configFlags = getConfigFlags(floatProperty);
        boolean zHasFlags = CommonUtils.hasFlags(configFlags, 1L);
        if (!zHasFlags && d != 1000000.0d && d != 1000100.0d && !(floatProperty instanceof ISpecificProperty)) {
            return d;
        }
        double value = AnimValueUtils.getValue(iAnimTarget, floatProperty, d);
        if (!zHasFlags || !AnimValueUtils.isValid(d)) {
            return value;
        }
        setConfigFlag(floatProperty, configFlags & (-2));
        double d2 = value + d;
        setMapValue(floatProperty, d2);
        return d2;
    }

    public long getConfigFlags(Object key) {
        AnimSpecialConfig specialConfig = this.mConfig.getSpecialConfig(key instanceof FloatProperty ? ((FloatProperty) key).getName() : (String) key);
        if (specialConfig != null) {
            return specialConfig.flags;
        }
        return 0L;
    }

    public AnimConfig getConfig() {
        return this.mConfig;
    }

    public AnimState remove(Object key) {
        this.mMap.remove(key);
        if (key instanceof FloatProperty) {
            this.mMap.remove(((FloatProperty) key).getName());
        }
        return this;
    }

    public FloatProperty getProperty(IAnimTarget iAnimTarget, Object target) {
        FloatProperty floatProperty = ((target instanceof String) && (iAnimTarget instanceof ViewTarget)) ? ViewTarget.getFloatProperty((String) target) : null;
        return floatProperty == null ? getProperty(target) : floatProperty;
    }

    public FloatProperty getProperty(Object key) {
        if (key instanceof FloatProperty) {
            return (FloatProperty) key;
        }
        String str = (String) key;
        if (CommonUtils.hasFlags(getConfigFlags(str), 4L)) {
            return new IntValueProperty(str);
        }
        return new ValueProperty(str);
    }

    public FloatProperty getTempProperty(Object key) {
        if (key instanceof FloatProperty) {
            return (FloatProperty) key;
        }
        String str = (String) key;
        ValueProperty valueProperty = CommonUtils.hasFlags(getConfigFlags(str), 4L) ? this.tempIntValueProperty : this.tempValueProperty;
        valueProperty.setName(str);
        return valueProperty;
    }

    public String toString() {
        return "\nState{\n\ttag='" + this.mTag + "',\n\tflags=" + this.flags + ",\n\tconfig=" + this.mConfig + ",\n\tmaps=" + ((Object) CommonUtils.mapToString(this.mMap, "    ")) + "\n}";
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // org.miui.animation.internal.DesignReview
    public String getDesignInfo() {
        String string;
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        sb.append("\"");
        sb.append("name");
        sb.append("\": ");
        sb.append("\"");
        sb.append(this.mAlias == null ? "null" : this.mAlias);
        sb.append("\", ");
        for (Object obj : this.mMap.keySet()) {
            if (obj instanceof FloatProperty) {
                string = ((FloatProperty) obj).getName();
            } else {
                string = obj.toString();
            }
            FloatProperty property = getProperty(obj);
            sb.append("\"");
            sb.append(string);
            sb.append("\": ");
            if (property == ViewPropertyExt.FOREGROUND || property == ViewPropertyExt.BACKGROUND || (property instanceof ColorProperty)) {
                int i = getInt((IIntValueProperty) property);
                if (i == 0) {
                    sb.append("\"#00000000\"");
                } else {
                    sb.append("\"#" + Integer.toHexString(i) + "\"");
                }
            } else if (property instanceof IIntValueProperty) {
                sb.append(getInt((IIntValueProperty) property));
            } else {
                sb.append(getFloat(property));
            }
            sb.append(", ");
        }
        int iLastIndexOf = sb.lastIndexOf(", ");
        sb.delete(iLastIndexOf, iLastIndexOf + 2);
        sb.append('}');
        return sb.toString();
    }
}

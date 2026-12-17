/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.controller;

import android.util.Log;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.internal.AnimValueUtils;
import org.miui.animation.internal.DesignReview;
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

public class AnimState implements DesignReview {

    private static final String TAG = "TAG_";
    private static final AtomicInteger sId = new AtomicInteger();

    private static final int STEP = 100;

    public static final int VIEW_SIZE = 1000000;
    public static final int VIEW_POS = VIEW_SIZE + STEP;

    public static final long FLAG_QUEUE = 0x1;
    public static final long FLAG_PARALLEL = 0x2;
    public static final long FLAG_IN_TOUCH = 0x4;

    ValueProperty tempValueProperty = new ValueProperty("");
    IntValueProperty tempIntValueProperty = new IntValueProperty("");

    /**
     * @hide
     */
    public final boolean needDuplicate;

    public long flags;
    private volatile Object mTag;

    // animation alias, for animation review by tester
    @Nullable
    private volatile String mAlias;
    private final AnimConfig mConfig = new AnimConfig();
    private final Map<Object, Double> mInitMap = new ConcurrentHashMap<>();
    private final Map<Object, Double> mMap = new ConcurrentHashMap<>();

    public static void alignState(AnimState state, Collection<UpdateInfo> updateList) {
        for (UpdateInfo update : updateList) {
            if (!state.contains(update.property)) {
                if (update.useInt) {
                    state.add(update.property, (int) update.animInfo.startValue);
                } else {
                    state.add(update.property, (float) update.animInfo.startValue);
                }
            }
        }
        List<Object> delList = ObjectPool.acquire(ArrayList.class);
        for (Object key : state.keySet()) {
            UpdateInfo update;
            if (key instanceof FloatProperty) {
                update = UpdateInfo.findBy(updateList, (FloatProperty) key);
            } else {
                update = UpdateInfo.findByName(updateList, (String) key);
            }
            if (update == null) {
                delList.add(key);
            }
        }
        for (Object key : delList) {
            state.remove(key);
        }
        ObjectPool.release(delList);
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
        setTag(t);
        needDuplicate = duplicate;
    }

    public AnimState(Object t, String alias, boolean duplicate) {
        setTag(t);
        setAlias(alias);
        needDuplicate = duplicate;
    }

    public final void setTag(Object tag) {
        mTag = tag != null ? tag : TAG + sId.incrementAndGet();
    }

    public final AnimState setAlias(String animAlias) {
        mAlias = animAlias;
        return this;
    }

    public void clear() {
        mConfig.clear();
        mInitMap.clear();
        mMap.clear();
    }

    public void set(AnimState state) {
        if (state == null) {
            return;
        }
        setTag(state.mTag);
        append(state);
    }

    private void append(AnimState state) {
        mConfig.copy(state.mConfig);
        mInitMap.clear();
        mInitMap.putAll(state.mInitMap);
        mMap.clear();
        mMap.putAll(state.mMap);
    }

    public Object getTag() {
        return mTag;
    }

    public @Nullable String getAlias() {
        return mAlias;
    }

    public AnimState add(String name, float value, long... flags) {
        if (flags.length > 0) {
            setConfigFlag(name, flags[0]);
        }
        return add(name, value);
    }

    public AnimState add(String name, int value, long... flags) {
        if (flags.length > 0) {
            setConfigFlag(name, flags[0] | AnimConfig.FLAG_INT);
        } else {
            setConfigFlag(name, getConfigFlags(name) | AnimConfig.FLAG_INT);
        }
        return add(name, value);
    }

    public AnimState add(ViewProperty property, float value, long... flags) {
        return add((FloatProperty) property, value, flags);
    }

    public AnimState add(ViewProperty property, int value, long... flags) {
        return add((FloatProperty) property, value, flags);
    }

    public AnimState add(FloatProperty property, float value, long... flags) {
        if (flags.length > 0) {
            setConfigFlag(property, flags[0]);
        }
        return add(property, value);
    }

    public AnimState add(FloatProperty property, int value, long... flags) {
        if (flags.length > 0) {
            setConfigFlag(property, flags[0] | AnimConfig.FLAG_INT);
        } else {
            setConfigFlag(property, getConfigFlags(property) | AnimConfig.FLAG_INT);
        }
        return add(property, value);
    }

    public AnimState add(Object key, double value) {
        if (Double.isNaN(value)) {
            Log.w(CommonUtils.TAG, "warning! the add value is NaN, will not add to AnimState. " +
                    "key: " + key + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        } else if (Double.isInfinite(value)) {
            Log.w(CommonUtils.TAG, "warning! the add value is Infinite, will not add to AnimState. " +
                    "key: " + key + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        if (removeInitMapValue(key)) {
            setConfigFlag(key, getConfigFlags(key) & ~AnimConfig.FLAG_AUTO_INIT);
        }
        setMapValue(key, value);
        return this;
    }

    public AnimState addWithInit(String name, float initValue, float value, long... flags) {
        if (flags.length > 0) {
            setConfigFlag(name, flags[0]);
        }
        return addWithInit(name, initValue, value);
    }

    public AnimState addWithInit(String name, int initValue, int value, long... flags) {
        if (flags.length > 0) {
            setConfigFlag(name, flags[0] | AnimConfig.FLAG_INT);
        } else {
            setConfigFlag(name, getConfigFlags(name) | AnimConfig.FLAG_INT);
        }
        return add(name, initValue, value);
    }

    public AnimState addWithInit(ViewProperty property, float initValue, float value, long... flags) {
        return addWithInit((FloatProperty) property, initValue, value, flags);
    }

    public AnimState addWithInit(ViewProperty property, int initValue, int value, long... flags) {
        return addWithInit((FloatProperty) property, initValue, value, flags);
    }

    public AnimState addWithInit(FloatProperty property, float initValue, float value, long... flags) {
        if (flags.length > 0) {
            setConfigFlag(property, flags[0]);
        }
        return addWithInit(property, initValue, value);
    }

    public AnimState addWithInit(FloatProperty property, int initValue, int value, long... flags) {
        if (flags.length > 0) {
            setConfigFlag(property, flags[0] | AnimConfig.FLAG_INT);
        } else {
            setConfigFlag(property, getConfigFlags(property) | AnimConfig.FLAG_INT);
        }
        return addWithInit(property, initValue, value);
    }

    public AnimState addWithInit(Object key, double initValue, double value) {
        if (Double.isNaN(initValue)) {
            Log.w(CommonUtils.TAG, "warning! the add initValue is NaN, will not add to AnimState. " +
                    "key: " + key + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        } else if (Double.isInfinite(initValue)) {
            Log.w(CommonUtils.TAG, "warning! the add initValue is Infinite, will not add to AnimState. " +
                    "key: " + key + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        if (Double.isNaN(value)) {
            Log.w(CommonUtils.TAG, "warning! the add value is NaN, will not add to AnimState. " +
                    "key: " + key + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        } else if (Double.isInfinite(value)) {
            Log.w(CommonUtils.TAG, "warning! the add value is Infinite, will not add to AnimState. " +
                    "key: " + key + " trace: " + Log.getStackTraceString(new Throwable()));
            return this;
        }
        setConfigFlag(key, getConfigFlags(key) | AnimConfig.FLAG_AUTO_INIT);
        setInitMapValue(key, initValue);
        setMapValue(key, value);
        return this;
    }

    public void setConfigFlag(Object key, long flag) {
        String name = key instanceof FloatProperty ? ((FloatProperty) key).getName() : (String) key;
        mConfig.queryAndCreateSpecial(name).flags = flag;
    }

    /**
     * @hide
     */
    public boolean contains(Object property) {
        if (property == null) {
            return false;
        }
        if (mMap.containsKey(property)) {
            return true;
        }
        if (property instanceof FloatProperty) {
            return mMap.containsKey(((FloatProperty) property).getName());
        }
        return false;
    }

    /**
     * @hide
     */
    public boolean isEmpty() {
        return mMap.isEmpty();
    }

    /**
     * @hide
     */
    public Set<Object> keySet() {
        return mMap.keySet();
    }

    public int getInt(IIntValueProperty property) {
        Double value = getMapValue(property);
        return value != null ? value.intValue() : Integer.MAX_VALUE;
    }

    public int getInt(String name) {
        return getInt(new IntValueProperty(name));
    }

    public float getFloat(FloatProperty property) {
        Double value = getMapValue(property);
        return value != null ? value.floatValue() : Float.MAX_VALUE;
    }

    public float getFloat(String name) {
        Double value = getMapValue(name);
        return value != null ? value.floatValue() : Float.MAX_VALUE;
    }

    public double get(IAnimTarget target, FloatProperty property) {
        Double value = getMapValue(property);
        if (value != null) {
            return getProperValue(target, property, value);
        }
        return Double.MAX_VALUE;
    }

    public double getInit(IAnimTarget target, FloatProperty property) {
        Double value = getInitMapValue(property);
        if (value != null) {
            return value;
        }
        return Double.MAX_VALUE;
    }

    private Double getInitMapValue(Object key) {
        Double initValue = mInitMap.get(key);
        if (initValue == null && key instanceof FloatProperty) {
            initValue = mInitMap.get(((FloatProperty) key).getName());
        }
        return initValue;
    }

    private void setInitMapValue(Object key, double value) {
        if (key instanceof FloatProperty && mInitMap.containsKey(((FloatProperty) key).getName())) {
            mInitMap.put(((FloatProperty) key).getName(), value);
        } else {
            mInitMap.put(key, value);
        }
    }

    private boolean removeInitMapValue(Object key) {
        if (key instanceof FloatProperty && mInitMap.containsKey(((FloatProperty) key).getName())) {
            mInitMap.remove(((FloatProperty) key).getName());
            return true;
        } else if (mInitMap.containsKey(key)){
            mInitMap.remove(key);
            return true;
        }
        return false;
    }

    private Double getMapValue(Object key) {
        Double value = mMap.get(key);
        if (value == null && key instanceof FloatProperty) {
            value = mMap.get(((FloatProperty) key).getName());
        }
        return value;
    }

    private void setMapValue(Object key, double value) {
        if (key instanceof FloatProperty && mMap.containsKey(((FloatProperty) key).getName())) {
            mMap.put(((FloatProperty) key).getName(), value);
        } else {
            mMap.put(key, value);
        }
    }

    private double getProperValue(IAnimTarget target, FloatProperty property, double value) {
        long flag = getConfigFlags(property);
        boolean isDelta = CommonUtils.hasFlags(flag, AnimConfig.FLAG_DELTA);
        if (isDelta || value == VIEW_SIZE || value == VIEW_POS
                || property instanceof ISpecificProperty) {
            double curValue = AnimValueUtils.getValue(target, property, value);
            if (isDelta && AnimValueUtils.isValid(value)) {
                setConfigFlag(property, flag & ~AnimConfig.FLAG_DELTA);
                curValue += value;
                setMapValue(property, curValue);
            }
            return curValue;
        }
        return value;
    }

    /**
     * @hide
     */
    public long getConfigFlags(Object key) {
        String name = key instanceof FloatProperty ? ((FloatProperty) key).getName() : (String) key;
        AnimSpecialConfig config = mConfig.getSpecialConfig(name);
        return config != null ? config.flags : 0;
    }

    public AnimConfig getConfig() {
        return mConfig;
    }

    public AnimState remove(Object key) {
        mMap.remove(key);
        if (key instanceof FloatProperty) {
            mMap.remove(((FloatProperty) key).getName());
        }
        return this;
    }

    /**
     * hide
     */
    public FloatProperty getProperty(Object key) {
        if (key instanceof FloatProperty) {
            return (FloatProperty) key;
        } else {
            FloatProperty property;
            String name = (String) key;
            if (CommonUtils.hasFlags(getConfigFlags(name), AnimConfig.FLAG_INT)) {
                property = new IntValueProperty(name);
            } else {
                property = new ValueProperty(name);
            }
            return property;
        }
    }

    /**
     * @hide
     */
    public FloatProperty getTempProperty(Object key) {
        if (key instanceof FloatProperty) {
            return (FloatProperty) key;
        } else {
            String name = (String) key;
            ValueProperty property = CommonUtils.hasFlags(getConfigFlags(name), AnimConfig.FLAG_INT)
                    ? tempIntValueProperty : tempValueProperty;
            property.setName((String) key);
            return property;
        }
    }

    @Override
    public String toString() {
        return "\nState{" +
                "tag='" + mTag + '\'' +
                ", flags=" + flags +
                ", config=" + mConfig +
                ", maps=" + CommonUtils.mapToString(mMap, "    ") +
                '}';
    }

    @Override
    public String getDesignInfo() {
        StringBuilder b = new StringBuilder();
        b.append('{');
        b.append("\"").append("name").append("\": ")
                .append("\"").append(mAlias == null? "null":mAlias).append("\", ");
        for (Object key : mMap.keySet()) {
            String propertyName;
            if (key instanceof FloatProperty) {
                propertyName = ((FloatProperty) key).getName();
            } else {
                propertyName = key.toString();
            }
            FloatProperty property = getProperty(key);
            b.append("\"").append(propertyName).append("\": ");
            if (property == ViewPropertyExt.FOREGROUND
                    || property == ViewPropertyExt.BACKGROUND
                    || property instanceof ColorProperty) {
                int color = getInt((IIntValueProperty) property);
                if (color == 0) {
                    b.append("\"#00000000\"");
                } else {
                    b.append("\"#" + Integer.toHexString(color) + "\"");
                }
            } else if (property instanceof IIntValueProperty) {
                int value = getInt((IIntValueProperty) property);
                b.append(value);
            } else {
                float value = getFloat(property);
                b.append(value);
            }
            b.append(", ");
        }
        int lastComma = b.lastIndexOf(", ");
        b.delete(lastComma, lastComma + 2);
        b.append('}');
        return b.toString();
    }
}

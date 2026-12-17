/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.base;

import android.os.Looper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.miui.animation.FolmeEase;
import org.miui.animation.internal.DesignReview;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.EaseManager;

public class AnimConfig implements DesignReview {

    public static final EaseManager.EaseStyle sDefEase = FolmeEase.spring(0.95f, 0.35f);

    public static final int TINT_AUTO = -1;
    public static final int TINT_ALPHA = TINT_AUTO + 1;
    public static final int TINT_OPAQUE = TINT_AUTO + 2;
    public static final int TINT_REGION_USER_DEFINED = TINT_AUTO + 4;

    public static final long FLAG_DELTA = 0x1;
    public static final long FLAG_INIT = 0x2;
    public static final long FLAG_INT = 0x4;
    public static final long FLAG_AUTO_INIT = 0x8;

    // ms
    public long delay;

    @Deprecated
    public long minDuration;

    public float fromSpeed = Float.MAX_VALUE;

    public EaseManager.EaseStyle ease;
    public boolean startImmediately;

    private final Map<String, AnimSpecialConfig> mSpecialNameMap;
    private Looper mObserverLooper = null;

    /**
     * @hide
     */
    public int tintMode = AnimConfig.TINT_AUTO;

    /**
     * @hide
     */
    public Object tag;
    /**
     * @hide
     */
    public long flags;
    /**
     * @hide
     */
    public final HashSet<TransitionListener> listeners;

    public AnimConfig() {
        this(false);
    }

    public AnimConfig(boolean isSpecial) {
        if (!isSpecial) {
            mSpecialNameMap = new HashMap<>();
            listeners = new HashSet<>();
        } else {
            mSpecialNameMap = null;
            listeners = null;
        }
    }

    public AnimConfig(AnimConfig src) {
        this(false);
        copy(src);
    }

    public void copy(AnimConfig src) {
        if (src != null && src != this) {
            delay = src.delay;
            ease = src.ease;
            listeners.addAll(src.listeners);
            tag = src.tag;
            flags = src.flags;
            fromSpeed = src.fromSpeed;
            startImmediately = src.startImmediately;
            minDuration = src.minDuration;
            tintMode = src.tintMode;
            if (mSpecialNameMap != null) {
                mSpecialNameMap.clear();
                mSpecialNameMap.putAll(src.mSpecialNameMap);
            }
        }
    }

    public void clear() {
        delay = 0;
        ease = null;
        listeners.clear();
        tag = null;
        flags = 0;
        fromSpeed = Float.MAX_VALUE;
        startImmediately = false;
        minDuration = 0;
        tintMode = TINT_AUTO;
        if (mSpecialNameMap != null) {
            mSpecialNameMap.clear();
        }
    }

    public AnimConfig setEase(EaseManager.EaseStyle e) {
        ease = e;
        return this;
    }

    public AnimConfig setEase(int style, float... factors) {
        ease = EaseManager.getStyle(style, factors);
        return this;
    }

    public AnimConfig setDelay(long d) {
        delay = d;
        return this;
    }

    public AnimConfig setFromSpeed(float speed) {
        fromSpeed = speed;
        return this;
    }

    public AnimConfig enableStartImmediately(boolean enable) {
        startImmediately = enable;
        return this;
    }

    public AnimConfig addListeners(TransitionListener... l) {
        Collections.addAll(listeners, l);
        return this;
    }

    public AnimConfig setTintMode(int mode) {
        tintMode = mode;
        return this;
    }

    public void addSpecialConfigs(AnimConfig src) {
        mSpecialNameMap.putAll(src.mSpecialNameMap);
    }

    public void setObserverLooper(@Nullable Looper observerLooper) {
        this.mObserverLooper = observerLooper;
    }

    public Looper getObserverLooper() {
        return mObserverLooper;
    }

    public AnimConfig removeListeners(TransitionListener... l) {
        if (l.length == 0) {
            listeners.clear();
        } else {
            listeners.removeAll(Arrays.asList(l));
        }
        return this;
    }

    public AnimConfig setTag(Object t) {
        tag = t;
        return this;
    }

    public AnimConfig setMinDuration(long md) {
        minDuration = md;
        return this;
    }

    public AnimConfig setSpecial(String name, long delay, float... velocity) {
        return setSpecial(name, null, delay, velocity);
    }

    public AnimConfig setSpecial(String name, EaseManager.EaseStyle ease, float... velocity) {
        return setSpecial(name, ease, 0, velocity);
    }

    public AnimConfig setSpecial(String name, EaseManager.EaseStyle ease, long delay, float... velocity) {
        AnimSpecialConfig sc = queryAndCreateSpecial(name, true);
        setSpecial(sc, ease, delay, velocity);
        return this;
    }

    public AnimConfig setSpecial(FloatProperty property, long delay, float... velocity) {
        return setSpecial(property, null, delay, velocity);
    }

    public AnimConfig setSpecial(FloatProperty property, EaseManager.EaseStyle ease, float... velocity) {
        setSpecial(property, ease, -1, velocity);
        return this;
    }

    public AnimConfig setSpecial(FloatProperty property, EaseManager.EaseStyle ease, long delay, float... velocity) {
        AnimSpecialConfig sc = queryAndCreateSpecial(property, true);
        setSpecial(sc, ease, delay, velocity);
        return this;
    }

    void setSpecial(AnimSpecialConfig sc, EaseManager.EaseStyle ease, long delay, float... velocity) {
        if (ease != null) {
            sc.setEase(ease);
        }
        if (delay > 0) {
            sc.setDelay(delay);
        }
        if (velocity.length > 0) sc.setFromSpeed(velocity[0]);
    }

    public AnimSpecialConfig getSpecialConfig(FloatProperty property) {
        return queryAndCreateSpecial(property, false);
    }

    public AnimSpecialConfig queryAndCreateSpecial(FloatProperty property) {
        return queryAndCreateSpecial(property, true);
    }

    public AnimSpecialConfig queryAndCreateSpecial(String name) {
        return queryAndCreateSpecial(name, true);
    }

    private AnimSpecialConfig queryAndCreateSpecial(FloatProperty property, boolean create) {
        if (property == null) {
            return null;
        }
        return queryAndCreateSpecial(property.getName(), create);
    }

    public AnimSpecialConfig getSpecialConfig(String name) {
        return queryAndCreateSpecial(name, false);
    }

    public AnimConfig setSpecial(FloatProperty property, AnimSpecialConfig sc) {
        if (sc != null) {
            mSpecialNameMap.put(property.getName(), sc);
        } else {
            mSpecialNameMap.remove(property.getName());
        }
        return this;
    }

    public AnimConfig setSpecial(String name, AnimSpecialConfig sc) {
        if (sc != null) {
            mSpecialNameMap.put(name, sc);
        } else {
            mSpecialNameMap.remove(name);
        }
        return this;
    }

    public Set<String> getSpecialSet() {
        return mSpecialNameMap.keySet();
    }

    private AnimSpecialConfig queryAndCreateSpecial(String name, boolean create) {
        AnimSpecialConfig sc = mSpecialNameMap.get(name);
        if (sc == null && create) {
            sc = new AnimSpecialConfig();
            mSpecialNameMap.put(name, sc);
        }
        return sc;
    }

    @Override
    public String toString() {
        return "AnimConfig@" + hashCode() + "{" +
                "delay=" + delay +
                ", minDuration=" + minDuration +
                ", ease=" + ease +
                ", fromSpeed=" + fromSpeed +
                ", startImmediately=" + startImmediately +
                ", tintMode=" + tintMode +
                ", tag=" + tag +
                ", flags=" + flags +
                ", listeners=" + listeners +
                ", specialNameMap = " + CommonUtils.mapToString(mSpecialNameMap, "    ") +
                '}';
    }

    @Override
    public String getDesignInfo() {
        StringBuilder b = new StringBuilder();
        b.append('{');
        List<String> specialString = null;
        b.append("\"").append("ease").append("\": ").append(ease != null ? ease.getDesignInfo():null);
        if (delay > 0) {
            b.append(", ");
            b.append("\"").append("delay").append("\": ").append(delay);
        }
        if (!mSpecialNameMap.isEmpty()) {
            for (String name : mSpecialNameMap.keySet()) {
                if (specialString == null) {
                    specialString = new ArrayList<>(mSpecialNameMap.size());
                }
                AnimSpecialConfig special = mSpecialNameMap.get(name);
                if (special != null && special.ease != null) {
                    specialString.add("\"" + name + "\":" + special.getDesignInfo());
                }
            }
        }
        if (specialString != null && !specialString.isEmpty()) {
            b.append(", ");
            b.append("\"").append("special").append("\": ");
            b.append('{');
            for (int i = 0; i < specialString.size(); i++) {
                b.append(specialString.get(i));
                if (i == specialString.size() - 1) {
                    break;
                }
                b.append(", ");
            }
            b.append("}");
        }
        b.append("}");
        return b.toString();
    }
}

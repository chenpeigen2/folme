package org.miui.animation.controller;

import android.util.ArrayMap;

import java.util.Map;

import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.physics.FactorOperator;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.EaseManager;

class StateManager {

    static final String TAG_SET_TO = "defaultSetTo";
    static final String TAG_TO = "defaultTo";
    static final String TAG_AUTO_SET_TO = "autoSetTo";

    final Map<Object, AnimState> mStateMap = new ArrayMap<>();
    Object mCurTag;

    final AnimState mToState = new AnimState(TAG_TO, true);
    final AnimState mSetToState = new AnimState(TAG_SET_TO, true);
    final AnimState mAutoSetToState = new AnimState(TAG_AUTO_SET_TO, true);

    StateHelper mStateHelper = new StateHelper();

    public boolean hasState(Object tag) {
        return mStateMap.containsKey(tag);
    }

    public void addState(AnimState state) {
        mStateMap.put(state.getTag(), state);
    }

    public AnimState getState(Object tag) {
        return getState(tag, true);
    }

    public AnimState getSetToState(IAnimTarget target, AnimConfigLink link, Object... propertyAndValues) {
        AnimState tempState = getStateByArgs(mSetToState, propertyAndValues);
        setAnimState(target, tempState, link, false, propertyAndValues);
        return tempState;
    }

    public AnimState getToState(IAnimTarget target, AnimConfigLink link, Object... propertyAndValues) {
        return getToState(target, link, false, propertyAndValues);
    }

    public AnimState getToState(IAnimTarget target, AnimConfigLink link, boolean withInit, Object... propertyAndValues) {
        AnimState state = getStateByArgs(getCurrentState(), propertyAndValues);
        setAnimState(target, state, link, withInit, propertyAndValues);
        return state;
    }

    private AnimState getState(Object tag, boolean create) {
        if (tag == null) {
            return null;
        }
        AnimState state;
        if (tag instanceof AnimState) {
            state = (AnimState) tag;
        } else {
            state = mStateMap.get(tag);
            if (state == null && create) {
                state = new AnimState(tag);
                addState(state);
            }
        }
        return state;
    }

    public void clear() {
        mStateMap.clear();
    }

    public AnimState setup(Object tag) {
        AnimState state;
        if (tag instanceof AnimState) {
            state =  (AnimState) tag;
        } else {
            state = mStateMap.get(tag);
            if (state == null) {
                state = new AnimState(tag);
                addState(state);
            }
        }
        mCurTag = state;
        return state;
    }

    public void addListener(TransitionListener listener) {
        getCurrentState().getConfig().addListeners(listener);
    }

    public void removeListener(TransitionListener listener) {
        getCurrentState().getConfig().removeListeners(listener);
    }

    public void setEase(EaseManager.EaseStyle ease, FloatProperty... properties) {
        AnimConfig config = getCurrentState().getConfig();
        if (properties.length == 0) {
            config.setEase(ease);
        } else {
            for (FloatProperty property : properties) {
                config.setSpecial(property, ease);
            }
        }
    }

    public void setEase(int style, FactorOperator... faOperators) {
        getCurrentState().getConfig()
                .setEase(EaseManager.getStyle(style, faOperators));
    }

    public void setEase(int style, float... factors) {
        getCurrentState().getConfig().setEase(style, factors);
    }

    public void setEase(FloatProperty property, int style, float... factors) {
        getCurrentState().getConfig().setSpecial(property, style, factors);
    }

    public void setStateFlags(Object tag, long flags) {
        AnimState state = getState(tag);
        state.flags = flags;
    }

    public void setTransitionFlags(Object tag, long flags, FloatProperty... properties) {
        AnimState state = getState(tag);
        AnimConfig config = state.getConfig();
        if (properties.length == 0) {
            config.flags = flags;
        } else {
            for (FloatProperty property : properties) {
                AnimSpecialConfig sc = config.getSpecialConfig(property);
                if (sc == null) {
                    sc = new AnimSpecialConfig();
                    config.setSpecial(property, sc);
                }
                sc.flags = flags;
            }
        }
    }

    public void addInitProperty(FloatProperty property, int value) {
        add(property, value, AnimConfig.FLAG_INIT);
    }

    public void addInitProperty(FloatProperty property, float value) {
        add(property, value, AnimConfig.FLAG_INIT);
    }

    public void addInitProperty(String propertyName, int value) {
        add(propertyName, value, AnimConfig.FLAG_INIT);
    }

    public void addInitProperty(String propertyName, float value) {
        add(propertyName, value, AnimConfig.FLAG_INIT);
    }

    public void add(String propertyName, float value) {
        getCurrentState().add(propertyName, value);
    }

    public void add(String propertyName, int value) {
        getCurrentState().add(propertyName, value);
    }

    public void add(String propertyName, float value, long flag) {
        AnimState state = getCurrentState();
        state.setConfigFlag(propertyName, flag);
        state.add(propertyName, value);
    }

    public void add(String propertyName, int value, long flag) {
        AnimState state = getCurrentState();
        state.setConfigFlag(propertyName, flag);
        state.add(propertyName, value);
    }

    public void add(FloatProperty property, int value) {
        getCurrentState().add(property, value);
    }

    public void add(FloatProperty property, float value) {
        getCurrentState().add(property, value);
    }

    public void add(FloatProperty property, int value, long flag) {
        AnimState state = getCurrentState();
        state.setConfigFlag(property, flag);
        state.add(property, value);
    }

    public void add(FloatProperty property, float value, long flag) {
        AnimState state = getCurrentState();
        state.setConfigFlag(property, flag);
        state.add(property, value);
    }

    public AnimState getCurrentState() {
        if (mCurTag == null) {
            mCurTag = mToState;
        }
        return getState(mCurTag);
    }

    public void addTempConfig(AnimState toState, AnimConfigLink configLink) {
        if (toState != mToState) {
            configLink.add(mToState.getConfig());
        }
    }

    public void clearTempState(AnimState state) {
        if (state == mToState || state == mSetToState) {
            state.clear();
        }
    }

    private AnimState getStateByArgs(Object defaultTag, Object... propertyAndValues) {
        AnimState state = null;
        if (propertyAndValues.length > 0) {
            state = getState(propertyAndValues[0], false);
            if (state == null) {
                state = getStateByName(propertyAndValues);
            }
        }
        if (state == null) {
            state = getState(defaultTag);
        }
        return state;
    }

    private AnimState getStateByName(Object... propertyAndValues) {
        Object first = propertyAndValues[0];
        Object second = propertyAndValues.length > 1 ? propertyAndValues[1] : null;
        if (first instanceof String && second instanceof String) {
            return getState(first, true);
        }
        return null;
    }

    public void setAnimState(IAnimTarget target, AnimState state, AnimConfigLink link, Object... propertyAndValues) {
        setAnimState(target, state, link, false, propertyAndValues);
    }

    public void setAnimState(IAnimTarget target, AnimState state, AnimConfigLink link, boolean withInit,
                              Object... propertyAndValues) {
        mStateHelper.parse(target, state, link, withInit, propertyAndValues);
    }
}

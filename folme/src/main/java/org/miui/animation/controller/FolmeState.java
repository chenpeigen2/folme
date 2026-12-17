package org.miui.animation.controller;

import android.util.Log;

import java.lang.reflect.Array;

import org.miui.animation.Folme;
import org.miui.animation.FolmeFactory;
import org.miui.animation.IAnimTarget;
import org.miui.animation.IStateStyle;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.internal.AndroidEngine;
import org.miui.animation.internal.PredictTask;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.physics.FactorOperator;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.EaseManager;
import org.miui.animation.utils.LogUtils;

public class FolmeState implements IFolmeStateStyle {

    final IAnimTarget mTarget;
    StateManager mStateMgr = new StateManager();

    AnimConfigLink mConfigLink = new AnimConfigLink();

    private boolean mEnableAnim = true;

    FolmeState(IAnimTarget target) {
        mTarget = target;
    }

    private AnimConfigLink getConfigLink() {
        return mConfigLink;
    }

    /**
     * run in target thread
     */
    private void doSetTo(final Object tag, final AnimConfigLink configLink) {
        if (mTarget == null) {
            return;
        }
        if (tag instanceof Integer || tag instanceof Float) {
            setTo(new Object[]{tag, configLink});
            return;
        }
        AnimState toState = getState(tag);
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("-> do FolmeState.setTo, tag:" + tag,"toState:" + toState);
        }
        mTarget.animManager.setTo(toState, configLink);
        mStateMgr.clearTempState(toState);
        configLink.clear();
    }

    /**
     * run in target thread
     */
    private void doFromTo(Object fromTag, Object toTag, AnimConfig... oneTimeConfig) {
        AnimConfigLink configLink = getConfigLink();
        for (AnimConfig config : oneTimeConfig) {
            configLink.add(config);
        }
        if (!mEnableAnim) {
            return;
        }
        mStateMgr.setup(toTag);
        if (fromTag != null) {
            setTo(fromTag);
        }
        AnimState toState = getState(toTag);
        mStateMgr.addTempConfig(toState, configLink);
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("-> do FolmeState fromTo from:" + fromTag,
                    "to:" + toTag,
                    "toState:" + toState);
        }
        // start FolmeEngine
        FolmeFactory.fromToState(mTarget, getState(fromTag), getState(toTag), configLink);
        mStateMgr.clearTempState(toState);
        configLink.clear();
    }

    public IAnimTarget getTarget() {
        return mTarget;
    }

    @Override
    public IStateStyle setTo(Object tag) {
        return setTo(tag, new AnimConfig[0]);
    }

    @Override
    public IStateStyle setTo(final Object tag, final AnimConfig... oneTimeConfig) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.setTo tag " + tag,
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> setTo by trace:" + LogUtils.getStackTrace(4));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("setTo tag=\"%s\", trace: %s", tag, LogUtils.getStackTrace(4)));
        }
        if (mTarget == null) {
            if (enableLogMain) {
                LogUtils.debug("-> warning!! FolmeState.setTo target is null!!");
            }
            return this;
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                doSetTo(tag, AnimConfigLink.linkConfig(oneTimeConfig));
            }
        });
        return this;
    }

    @Override
    public IStateStyle setTo(Object... propertyAndValues) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.setTo propertyAndValues",
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> setTo by trace:" + LogUtils.getStackTrace(4));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("setTo propertyAndValues target=\"%s\", trace: %s", mTarget, LogUtils.getStackTrace(4)));
        }
        if (mTarget == null) {
            if (enableLogMain) {
                LogUtils.debug("warning!! FolmeState.setTo target is null!!");
            }
            return this;
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                AnimConfigLink configLink = getConfigLink();
                AnimState state = mStateMgr.getSetToState(mTarget, configLink, propertyAndValues);
                doSetTo(state, configLink);
            }
        });
        return this;
    }

    @Override
    public IStateStyle to(AnimConfig... oneTimeConfig) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.to oneTimeConfig",
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> to by trace:" + LogUtils.getStackTrace(5));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("to oneTimeConfig target=\"%s\", trace: %s", mTarget, LogUtils.getStackTrace(5)));
        }
        if (mTarget == null) {
            if (enableLogMain) {
                LogUtils.debug("warning!! FolmeState.to target is null!!");
            }
            return this;
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                doFromTo(null, getCurrentState(), oneTimeConfig);
            }
        });
        return this;
    }

    @Override
    public IStateStyle to(Object tag, AnimConfig... oneTimeConfig) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (tag instanceof AnimState || mStateMgr.hasState(tag)) {
            if (enableLogMain) {
                LogUtils.debug("FolmeState.to tag with oneTimeConfig",
                        "target " + mTarget);
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("-> to by trace:" + LogUtils.getStackTrace(5));
                }
            }
            if (LogUtils.isLogDesignEnable()) {
                Log.i(CommonUtils.D_TAG,
                        String.format("to tag with oneTimeConfig target=\"%s\", trace: %s", mTarget, LogUtils.getStackTrace(5)));
            }
            if (mTarget == null) {
                if (enableLogMain) {
                    LogUtils.debug("warning!! FolmeState.to target is null!!");
                }
                return this;
            }
            mTarget.post(new Runnable() {
                @Override
                public void run() {
                    doFromTo(null, getState(tag), oneTimeConfig);
                }
            });
            return this;
        } else if (tag.getClass().isArray()) {
            int length = Array.getLength(tag);
            Object[] argArray = new Object[length + oneTimeConfig.length];
            System.arraycopy(tag, 0, argArray, 0, length);
            System.arraycopy(oneTimeConfig, 0, argArray, length, oneTimeConfig.length);
            return to(argArray);
        }
        return to(new Object[]{tag, oneTimeConfig});
    }

    @Override
    public IStateStyle to(Object... propertyAndValues) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.to propertyAndValues",
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> to by trace:" + LogUtils.getStackTrace(4));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("to propertyAndValues target=\"%s\", trace: %s", mTarget, LogUtils.getStackTrace(4)));
        }
        if (mTarget == null) {
            if (enableLogMain) {
                LogUtils.debug("warning!! FolmeState.to target is null!!");
            }
            return this;
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                doFromTo(null, mStateMgr.getToState(getTarget(), getConfigLink(), propertyAndValues));
            }
        });
        return this;
    }

    @Override
    public IStateStyle then(Object tag, AnimConfig... oneTimeConfig) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.then tag with oneTimeConfig",
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> to by trace:" + LogUtils.getStackTrace(4));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("to tag with oneTimeConfig target=\"%s\", trace: %s", mTarget, LogUtils.getStackTrace(4)));
        }
        if (mTarget == null) {
            if (enableLogMain) {
                LogUtils.debug("warning!! FolmeState.to target is null!!");
            }
            return this;
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                mStateMgr.setStateFlags(tag, AnimState.FLAG_QUEUE);
                doFromTo(null, tag, oneTimeConfig);
            }
        });
        return this;
    }

    @Override
    public IStateStyle toWithInit(Object... propertyAndValues) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.toWithInit propertyAndValues",
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> toWithInit by trace:" + LogUtils.getStackTrace(4));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("toWithInit propertyAndValues target=\"%s\", trace: %s", mTarget, LogUtils.getStackTrace(4)));
        }
        if (mTarget == null) {
            if (enableLogMain) {
                LogUtils.debug("warning!! FolmeState.toWithInit target is null!!");
            }
            return this;
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                doFromTo(null, mStateMgr.getToState(getTarget(), getConfigLink(), true, propertyAndValues));
            }
        });
        return this;
    }

    @Override
    public IStateStyle fromTo(Object fromTag, Object toTag, AnimConfig... oneTimeConfig) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.fromTo enter from " + fromTag
                    ,"to " + toTag,
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> fromTo by trace:" + LogUtils.getStackTrace(5));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("setTo propertyAndValues from=\"%s\", to=\"%s\", trace: %s",
                            fromTag, toTag, LogUtils.getStackTrace(5)));
        }
        if (mTarget == null) {
            if (enableLogMain) {
                LogUtils.debug("warning!! FolmeState.fromTo target is null!!");
            }
            return this;
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                doFromTo(fromTag, toTag, oneTimeConfig);
            }
        });
        return this;
    }

    @Override
    public void enableDefaultAnim(boolean enable) {
        mEnableAnim = enable;
    }

    @Override
    public void clean() {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeState.clean " + mTarget + " trace " + LogUtils.getStackTrace(5));
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                cancel();
                mStateMgr.clear();
                mEnableAnim = true;
                mConfigLink.clear();
            }
        });
    }

    @Override
    public void cancel() {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.cancel empty params " +
                    "target " + mTarget);
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                if (mTarget.animManager.isAnimRunning()) {
                    AnimState toState = mStateMgr.getToState(mTarget, getConfigLink());
                    //mTarget.animManager.cancel(toState);
                    AndroidEngine.getInst().cancel(mTarget, toState);
                }
            }
        });
    }

    @Override
    public void cancel(FloatProperty... properties) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.cancel FloatProperties " +
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> cancel by trace:" + LogUtils.getStackTrace(5));
            }
        }
        if (CommonUtils.isArrayEmpty(properties)) {
            cancel();
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                if (mTarget.animManager.isAnimRunning()) {
                    //mTarget.animManager.cancel(properties);
                    AndroidEngine.getInst().cancel(mTarget, properties);
                }
            }
        });
    }

    @Override
    public void cancel(String... propertyNames) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.cancel PropertyNames " +
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> cancel by trace:" + LogUtils.getStackTrace(5));
            }
        }
        if (CommonUtils.isArrayEmpty(propertyNames)) {
            cancel();
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                if (mTarget.animManager.isAnimRunning()) {
                    if (CommonUtils.isArrayEmpty(propertyNames)) {
                        AnimState toState = mStateMgr.getToState(mTarget, getConfigLink());
                        //mTarget.animManager.cancel(toState);
                        AndroidEngine.getInst().cancel(mTarget, toState);
                        return;
                    }
                    //mTarget.animManager.cancel(propertyNames);
                    AndroidEngine.getInst().cancel(mTarget, propertyNames);
                }
            }
        });
    }

    @Override
    public void end(Object... propertyList) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug("FolmeState.end propertyList " +
                    "target " + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> end by trace:" + LogUtils.getStackTrace(5));
            }
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                if (CommonUtils.isArrayEmpty(propertyList)) {
                    AnimState toState = mStateMgr.getToState(mTarget, getConfigLink());
                    AndroidEngine.getInst().end(mTarget, toState);
                    return;
                }
                if (propertyList.length > 0) {
                    if (propertyList[0] instanceof FloatProperty) {
                        FloatProperty[] propList = new FloatProperty[propertyList.length];
                        System.arraycopy(propertyList, 0, propList, 0, propertyList.length);
                        AndroidEngine.getInst().end(mTarget, propList);
                    } else {
                        String[] propList = new String[propertyList.length];
                        System.arraycopy(propertyList, 0, propList, 0, propertyList.length);
                        AndroidEngine.getInst().end(mTarget, propList);
                    }
                }
            }
        });
    }

    @Override
    public long predictDuration(Object... propertyAndValues) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeState.predictDuration target:" + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> predictDuration by trace:" + LogUtils.getStackTrace(4));
            }
        }
        AnimConfigLink configLink = new AnimConfigLink();
        AnimState state = mStateMgr.getToState(mTarget, configLink, propertyAndValues);
        long duration = PredictTask.predictDuration(mTarget, null, state, configLink);
        mStateMgr.clearTempState(state);
        configLink.clear();
        return duration;
    }

    @Override
    public IStateStyle then(Object... propertyAndValues) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeState.then target:" + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> then by trace:" + LogUtils.getStackTrace(4));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("then propertyAndValues target=\"%s\", trace: %s",
                            mTarget, LogUtils.getStackTrace(4)));
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                AnimState animState = getState(propertyAndValues);
                animState.flags = AnimState.FLAG_QUEUE;
                mStateMgr.setAnimState(getTarget(), animState, getConfigLink(), propertyAndValues);
                doFromTo(null, animState);
            }
        });
        return this;
    }

    @Override
    public IStateStyle autoSetTo(Object... propertyAndValues) {
        // TODO:
        return this;
    }

    @Override
    public IStateStyle setFlags(long flag) {
        if (mTarget == null) {
            return this;
        }
        mTarget.post(() -> mTarget.setFlags(flag));
        return this;
    }

    @Override
    public AnimState getState(Object tag) {
        return mStateMgr.getState(tag);
    }

    @Override
    public void addState(AnimState state) {
        mStateMgr.addState(state);
    }

    @Override
    public IStateStyle setup(Object tag) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeState.setup tag:" + tag, "target:"+mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> setup by trace:" + LogUtils.getStackTrace(5));
            }
        }
        if (LogUtils.isLogDesignEnable()) {
            Log.i(CommonUtils.D_TAG,
                    String.format("setup tag=\"%s\", trace: %s",
                            tag, LogUtils.getStackTrace(5)));
        }
        mStateMgr.setup(tag);
        return this;
    }

    @Override
    public IStateStyle set(Object tag) {
        mStateMgr.setup(tag);
        return this;
    }

    @Override
    public IStateStyle addListener(TransitionListener listener) {
        mStateMgr.addListener(listener);
        return this;
    }

    @Override
    public IStateStyle removeListener(TransitionListener listener) {
        mStateMgr.removeListener(listener);
        return this;
    }

    @Override
    public IStateStyle addInitProperty(FloatProperty property, int value) {
        mStateMgr.addInitProperty(property, value);
        return this;
    }

    @Override
    public IStateStyle addInitProperty(FloatProperty property, float value) {
        mStateMgr.addInitProperty(property, value);
        return this;
    }

    @Override
    public IStateStyle addInitProperty(String propertyName, int value) {
        mStateMgr.addInitProperty(propertyName, value);
        return this;
    }

    @Override
    public IStateStyle addInitProperty(String propertyName, float value) {
        mStateMgr.addInitProperty(propertyName, value);
        return this;
    }

    @Override
    public IStateStyle add(FloatProperty property, int value, long flag) {
        mStateMgr.add(property, value, flag);
        return this;
    }

    @Override
    public IStateStyle add(String propertyName, int value, long flag) {
        mStateMgr.add(propertyName, value, flag);
        return this;
    }

    @Override
    public IStateStyle add(FloatProperty property, int value) {
        mStateMgr.add(property, value);
        return this;
    }

    @Override
    public IStateStyle add(FloatProperty property, float value) {
        mStateMgr.add(property, value);
        return this;
    }

    @Override
    public IStateStyle add(FloatProperty property, float value, long flag) {
        mStateMgr.add(property, value, flag);
        return this;
    }

    @Override
    public IStateStyle add(String propertyName, int value) {
        mStateMgr.add(propertyName, value);
        return this;
    }

    @Override
    public IStateStyle add(String propertyName, float value) {
        mStateMgr.add(propertyName, value);
        return this;
    }

    @Override
    public IStateStyle add(String propertyName, float value, long flag) {
        mStateMgr.add(propertyName, value, flag);
        return this;
    }

    @Deprecated
    @Override
    public IStateStyle setConfig(AnimConfig config, FloatProperty... properties) {
        return this;
    }

    @Override
    public IStateStyle setEase(EaseManager.EaseStyle ease, FloatProperty... properties) {
        mStateMgr.setEase(ease, properties);
        return this;
    }

    @Deprecated
    @Override
    public IStateStyle setEase(int style, float... factors) {
        mStateMgr.setEase(style, factors);
        return this;
    }

    @Override
    public IStateStyle setEase(FloatProperty property, int style, float... factors) {
        mStateMgr.setEase(property, style, factors);
        return this;
    }

    @Override
    public IStateStyle setEase(int style, FactorOperator... faOperators) {
        mStateMgr.setEase(style, faOperators);
        return this;
    }

    @Override
    public AnimState getCurrentState() {
        return mStateMgr.getCurrentState();
    }

    @Override
    public float getPredictValue(FloatProperty property, float... friction) {
        float velocity = (float) mTarget.getVelocity(property);
        float value = mTarget.getValue(property);
        float ThresholdVelocity = (float) Folme.getTarget(mTarget).getThresholdVelocity(property);
        if (velocity != 0) {
            ThresholdVelocity = Math.signum(velocity) * Math.abs(ThresholdVelocity);
        }

        if (friction == null || friction.length == 0) {
            return value + Folme.getPredictDistance(velocity, ThresholdVelocity);
        } else {
            return value + Folme.getPredictDistanceWithFriction(velocity, friction[0], ThresholdVelocity);
        }
    }

    @Override
    public float getPredictFriction(FloatProperty property, float targetValue) {//获取需要传入的friction
        float velocity = (float) mTarget.getVelocity(property);
        if (velocity == 0f) {
            return -1f;
        }
        float value = mTarget.getValue(property);
        float thresholdVelocity = Math.signum(velocity) * (float) Folme.getTarget(mTarget).getThresholdVelocity(property);
        return Folme.getPredictFriction(value, targetValue, velocity, thresholdVelocity);
    }

    @Override
    public IStateStyle setTransitionFlags(long flags, FloatProperty... properties) {
        mStateMgr.setTransitionFlags(mStateMgr.getCurrentState(), flags, properties);
        return this;
    }

    @Deprecated
    @Override
    public void addConfig(Object tag, AnimConfig... configs) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeState.addConfig warning!! this interface can not work, target:" + mTarget);
            if (LogUtils.isLogMoreEnable()) {
                LogUtils.debug("-> addConfig by trace:" + LogUtils.getStackTrace(5));
            }
        }
    }
}

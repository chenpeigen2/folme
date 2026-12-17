package org.miui.animation.controller;

import org.miui.animation.IAnimTarget;
import org.miui.animation.IStateContainer;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.property.FloatProperty;

/**
 * @hide
 */
public abstract class FolmeBase implements IStateContainer  {

    IFolmeStateStyle mState;

    FolmeBase(IAnimTarget... targets) {
        mState = StateComposer.composeStyle(targets);
    }

    public void clean() {
        if (mState != null) {
            mState.clean();
        }
    }

    @Override
    public void end(Object... properties) {
        if (mState != null) {
            mState.end(properties);
        }
    }

    @Override
    public void cancel() {
        if (mState != null) {
            mState.cancel();
        }
    }

    @Override
    public void cancel(FloatProperty... properties) {
        if (mState != null) {
            mState.cancel(properties);
        }
    }

    @Override
    public void cancel(String... propertyNames) {
        if (mState != null) {
            mState.cancel(propertyNames);
        }
    }

    @Override
    public void enableDefaultAnim(boolean enable) {
        if (mState != null) {
            mState.enableDefaultAnim(enable);
        }
    }

    @Override
    public void addConfig(Object tag, AnimConfig... configs) {
        if (mState != null) {
            mState.addConfig(tag, configs);
        }
    }
}

/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.controller;

import java.util.Collection;

import org.miui.animation.IAnimTarget;
import org.miui.animation.IVisibleStyle;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.FolmeEase;

/**
 * @hide
 */
public class FolmeVisible extends FolmeBase implements IVisibleStyle {

    private static final String ALIAS_VISIBLE_SHOW = "visibleShow";
    private static final String ALIAS_VISIBLE_HIDE = "visibleHide";
    private boolean mHasMove;
    private boolean mHasScale;
    private boolean mSetBound;

    private final AnimConfig mDefConfig = new AnimConfig().addListeners(new TransitionListener() {
        @Override
        public void onBegin(Object toTag, Collection<UpdateInfo> updateList) {
            if (toTag.equals(VisibleType.SHOW) && mSetBound) {
                AnimState.alignState(mState.getState(VisibleType.HIDE), updateList);
            }
        }
    });

    public FolmeVisible(IAnimTarget... targets) {
        super(targets);
        mState.addState(new AnimState(VisibleType.SHOW, ALIAS_VISIBLE_SHOW));
        mState.addState(new AnimState(VisibleType.HIDE, ALIAS_VISIBLE_HIDE));
        useAutoAlpha(true);
    }

    @Override
    public void clean() {
        super.clean();
        mHasMove = mHasScale = false;
    }

    @Override
    public IVisibleStyle setBound(int left, int top, int width, int height) {
        mSetBound = true;
        mState.getState(VisibleType.SHOW)
                .add(ViewProperty.X, left)
                .add(ViewProperty.Y, top)
                .add(ViewProperty.WIDTH, width)
                .add(ViewProperty.HEIGHT, height);
        return this;
    }

    @Override
    public IVisibleStyle useAutoAlpha(boolean useAutoAlpha) {
        FloatProperty autoAlpha = ViewProperty.AUTO_ALPHA;
        FloatProperty alpha = ViewProperty.ALPHA;
        if (useAutoAlpha) {
            mState.getState(VisibleType.SHOW).remove(alpha).add(autoAlpha, 1f);
            mState.getState(VisibleType.HIDE).remove(alpha).add(autoAlpha, 0f);
        } else {
            mState.getState(VisibleType.SHOW).remove(autoAlpha).add(alpha, 1f);
            mState.getState(VisibleType.HIDE).remove(autoAlpha).add(alpha, 0f);
        }
        return this;
    }

    @Override
    public IVisibleStyle setFlags(long flag) {
        mState.setFlags(flag);
        return this;
    }

    @Override
    public IVisibleStyle setAlpha(float alpha, VisibleType... type) {
        mState.getState(getType(type)).add(ViewProperty.AUTO_ALPHA, alpha);
        return this;
    }

    @Override
    public IVisibleStyle setScale(float scale, VisibleType... type) {
        mHasScale = true;
        mState.getState(getType(type))
                .add(ViewProperty.SCALE_Y, scale)
                .add(ViewProperty.SCALE_X, scale);
        return this;
    }

    private VisibleType getType(VisibleType... type) {
        return type.length > 0 ? type[0] : VisibleType.HIDE;
    }

    @Override
    public IVisibleStyle setMove(int moveX, int moveY) {
        return setMove(moveX, moveY, VisibleType.HIDE);
    }

    @Override
    public IVisibleStyle setMove(int moveX, int moveY, VisibleType... type) {
        mHasMove = Math.abs(moveX) > 0 || Math.abs(moveY) > 0;
        if (mHasMove) {
            mState.getState(getType(type))
                    .add(ViewProperty.X, moveX, AnimConfig.FLAG_DELTA)
                    .add(ViewProperty.Y, moveY, AnimConfig.FLAG_DELTA);
        }
        return this;
    }

    @Override
    public IVisibleStyle setShowDelay(long delay) {
        mState.getState(VisibleType.SHOW).getConfig().delay = delay;
        return this;
    }

    @Override
    public void show(AnimConfig... config) {
        mState.to(VisibleType.SHOW, getConfig(VisibleType.SHOW, config));
    }

    @Override
    public void hide(AnimConfig... config) {
        mState.to(VisibleType.HIDE, getConfig(VisibleType.HIDE, config));
    }

    @Override
    public IVisibleStyle setShow() {
        mState.setTo(VisibleType.SHOW);
        return this;
    }

    @Override
    public IVisibleStyle setHide() {
        mState.setTo(VisibleType.HIDE);
        return this;
    }

    private AnimConfig[] getConfig(VisibleType type, AnimConfig... config) {
        if (!mHasScale && !mHasMove) {
            mDefConfig.setEase(type == VisibleType.SHOW
                    ? FolmeEase.sinInOut(300L)
                    : FolmeEase.spring( 1f, 0.15f)
            );
        } else if (mHasScale && !mHasMove) {
            mDefConfig.setEase(type == VisibleType.SHOW
                    ? FolmeEase.spring( 0.6f, 0.35f)
                    : FolmeEase.spring( 0.75f, 0.2f)
            );
        } else if (!mHasScale) {
            mDefConfig.setEase(type == VisibleType.SHOW
                    ? FolmeEase.spring( 0.75f, 0.35f)
                    : FolmeEase.spring( 0.75f, 0.25f)
            );
        } else {
            mDefConfig.setEase(type == VisibleType.SHOW
                    ? FolmeEase.spring( 0.65f, 0.35f)
                    : FolmeEase.spring( 0.75f, 0.25f)
            );
        }
        return CommonUtils.mergeArray(config, mDefConfig);
    }
}

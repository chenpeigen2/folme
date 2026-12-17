package org.miui.animation.controller;

import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.miui.animation.FolmeEase;
import org.miui.animation.IAnimTarget;
import org.miui.animation.IBlinkStyle;
import org.miui.animation.ITouchStyle;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.internal.BlinkStateObserver;
import org.miui.animation.internal.BlinkStateSubject;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.styles.ForegroundColorStyle;
import org.miui.animation.utils.EaseManager;
import org.miui.animation.utils.LogUtils;
import org.miui.folme.R;


public class FolmeBlink extends FolmeBase implements IBlinkStyle, BlinkStateSubject {

    private static final String ALIAS_BLINK_HIGHLIGHT = "blinkHighLight";
    private static final String ALIAS_BLINK_NORMAL = "blinkNormal";
    private long mInterval = 0;
    private int mLimitCount = 1;
    int mFlashCount = 0;

    private List<BlinkStateObserver> mBlinkStateObserverList = new CopyOnWriteArrayList<>();

    private Drawable[] mOriginFgs;
    private IAnimTarget[] mTargets;
    private boolean mBlinkEnabled = true;

    private AnimConfig mToHighlightConfig = new AnimConfig()
            .setEase(FolmeEase.cubicOut(600));
    private AnimConfig mToNormalConfig = new AnimConfig()
            .setEase(FolmeEase.sinInOut(400));
    private AnimConfig mStopConfig = new AnimConfig()
            .setEase(FolmeEase.cubicOut(100));

    private Runnable mBlinkTask = new Runnable() {
        @Override
        public void run() {
            if (mBlinkEnabled) {
                mState.to(mState.getState(BlinkType.HIGHLIGHT), mToHighlightConfig);
            }
        }
    };


    @Override
    public IBlinkStyle resetConfig() {
        this.mToHighlightConfig.setEase(FolmeEase.cubicOut(600))
                .addListeners(new TransitionListener() {
                    @Override
                    public void onComplete(Object toTag) {
                        super.onComplete(toTag);
                        if (LogUtils.isLogMainEnabled()) {
                            LogUtils.debug("blink.reset: onComplete " + toTag);
                        }
                        mState.to(mState.getState(BlinkType.NORMAL), mToNormalConfig);
                    }
                });
        this.mToNormalConfig.setEase(FolmeEase.sinInOut(400))
                .addListeners(new TransitionListener() {
                    @Override
                    public void onComplete(Object toTag) {
                        super.onComplete(toTag);
                        mFlashCount++;
                        Object target = mState.getTarget().getTargetObject();
                        if (mFlashCount == mLimitCount || target == null) {
                            mFlashCount = 0;
                            restoreOriginFgs(mTargets);
                            notifyState(true);
                            return;
                        }
                        doStartBlink();
                    }
                });
        this.mFlashCount = 0;
        this.mInterval = 0;
        this.mLimitCount = 1;
        return this;
    }


    @Override
    public IBlinkStyle setToHighlightConfig(AnimConfig animConfig) {
        this.mToHighlightConfig = animConfig;
        this.mToHighlightConfig.addListeners(new TransitionListener() {
            @Override
            public void onComplete(Object toTag) {
                super.onComplete(toTag);
                mState.to(mState.getState(BlinkType.NORMAL), mToNormalConfig);
            }
        });
        return this;
    }

    @Override
    public IBlinkStyle setToNormalConfig(AnimConfig animConfig) {
        this.mToNormalConfig = animConfig;
        this.mToNormalConfig.addListeners(new TransitionListener() {
            @Override
            public void onComplete(Object toTag) {
                super.onComplete(toTag);
                mFlashCount++;
                Object target = mState.getTarget().getTargetObject();
                if (mFlashCount == mLimitCount || target == null) {
                    mFlashCount = 0;
                    restoreOriginFgs(mTargets);
                    notifyState(true);
                    return;
                }
                doStartBlink();
            }
        });
        return this;
    }

    @Override
    public IBlinkStyle setInterval(long interval) {
        this.mInterval = interval;
        return this;
    }

    @Override
    public IBlinkStyle setLimitCount(int limitCount) {
        this.mLimitCount = limitCount;
        return this;
    }

    public FolmeBlink(IAnimTarget... targets) {
        super(targets);
        mTargets = targets;
        saveOriginFgs(mTargets);
        mState.addState(new AnimState(BlinkType.HIGHLIGHT, ALIAS_BLINK_HIGHLIGHT));
        mState.addState(new AnimState(BlinkType.NORMAL, ALIAS_BLINK_NORMAL));
        setTintColor();
        mToNormalConfig.addListeners(new TransitionListener() {
            @Override
            public void onComplete(Object toTag) {
                super.onComplete(toTag);
                mFlashCount++;
                if (LogUtils.isLogMainEnabled()) {
                    LogUtils.debug("blink: onComplete " + toTag + " flashcount=" + mFlashCount);
                }
                Object target = mState.getTarget().getTargetObject();
                if (mFlashCount == mLimitCount || target == null) {
                    mFlashCount = 0;
                    restoreOriginFgs(mTargets);
                    notifyState(true);
                    return;
                }
                doStartBlink();
            }
        });
        mToHighlightConfig.addListeners(new TransitionListener() {
            @Override
            public void onComplete(Object toTag) {
                super.onComplete(toTag);
                if (LogUtils.isLogMainEnabled()) {
                    LogUtils.debug("blink: onComplete " + toTag);
                }
                mState.to(mState.getState(BlinkType.NORMAL), mToNormalConfig);
            }
        });
        mStopConfig.addListeners(new TransitionListener() {
            @Override
            public void onComplete(Object toTag) {
                super.onComplete(toTag);
                mState.cancel(ViewPropertyExt.FOREGROUND);
                mFlashCount = 0;
                mBlinkEnabled = false;
                restoreOriginFgs(mTargets);
            }

            @Override
            public void onCancel(Object toTag) {
                super.onCancel(toTag);
                mState.cancel(ViewPropertyExt.FOREGROUND);
                mFlashCount = 0;
                mBlinkEnabled = false;
                restoreOriginFgs(mTargets);
            }
        });
    }

    private void setTintColor() {
        int tintColor = Color.argb((int) (255 * 0.08f), 0, 0, 0);
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            View view = (View) target;
            int colorRes = R.color.miuix_folme_color_blink_tint;
            tintColor = view.getResources().getColor(colorRes);
        }
        FloatProperty propFg = ViewPropertyExt.FOREGROUND;
        mState.getState(BlinkType.HIGHLIGHT).add(propFg, tintColor);
        mState.getState(BlinkType.NORMAL).add(propFg, 0);
    }

    @Override
    public IBlinkStyle setBlinkRect(RectF blinkRect, ITouchStyle.TouchRectGravity rectGravity) {
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect, blinkRect);
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect_gravity, rectGravity);
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect_location_mode,
                ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_RELATIVE);
        return this;
    }

    @Override
    public IBlinkStyle setBlinkPadding(float left, float top, float right, float bottom) {
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_padding_rect, new RectF(left, top, right, bottom));
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect_location_mode,
                ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_PADDING);
        return this;
    }

    @Override
    public IBlinkStyle setBlinkRadius(float Radius) {
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_corners, Radius);
        return this;
    }

    @Override
    public IBlinkStyle setBlinkRadius(float topLeftRadius, float topRightRadius, float bottomRightRadius, float bottomLeftRadius) {
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_corners, new RectF(topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius));
        return this;
    }

    @Override
    public IBlinkStyle setTintMode(int tintMode) {
        mToHighlightConfig.setTintMode(tintMode);
        mToNormalConfig.setTintMode(tintMode);
        return this;
    }

    private void setTargetValue(int animationId, Object obj) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            ((View) target).setTag(animationId, obj);
        }
    }

    @Override
    public void startBlink(AnimConfig... config) {
        if (config.length > 0) {
            setToHighlightConfig(config[0]);
            if (config.length > 1 && config[0] != config[1]) {
                setToNormalConfig(config[1]);
            }
        }
        mBlinkEnabled = true;
        doStartBlink();
    }

    @Override
    public void startBlink(int limitCount, AnimConfig... config) {
        this.mLimitCount = limitCount;
        if (config.length > 0) {
            setToHighlightConfig(config[0]);
            if (config.length > 1 && config[0] != config[1]) {
                setToNormalConfig(config[1]);
            }
        }
        mBlinkEnabled = true;
        doStartBlink();
    }


    @Override
    public void stopBlink() {
        mState.getTarget().handler.removeCallbacks(mBlinkTask);
        mState.to(mState.getState(BlinkType.NORMAL), mStopConfig);
    }

    @Override
    public void attach(BlinkStateObserver blinkStateObserver) {
        mBlinkStateObserverList.add(blinkStateObserver);
    }

    @Override
    public void detach(BlinkStateObserver blinkStateObserver) {
        mBlinkStateObserverList.remove(blinkStateObserver);
    }

    @Override
    public void notifyState(boolean isFinished) {
        for (BlinkStateObserver blinkStateObserver : mBlinkStateObserverList) {
            blinkStateObserver.updateBlinkState(isFinished);
        }
    }

    private void doStartBlink() {
        if (mBlinkTask != null) {
            mState.getTarget().handler.postDelayed(mBlinkTask, mFlashCount == 0 ? 0 : mInterval);
        }
    }

    private void saveOriginFgs(IAnimTarget[] targets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mOriginFgs = new Drawable[targets.length];
            for (int i = 0; i < targets.length; i++) {
                IAnimTarget target = targets[i];
                if (target.getTargetObject() instanceof View) {
                    mOriginFgs[i] = ((View) target.getTargetObject()).getForeground();
                }
            }
        }
    }

    private void restoreOriginFgs(IAnimTarget[] targets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            for (int i = 0; i < targets.length; i++) {
                IAnimTarget target = targets[i];
                if (target.getTargetObject() instanceof View) {
                    ((View) target.getTargetObject()).setForeground(mOriginFgs[i]);
                }
            }
        }
    }
}

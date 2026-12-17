/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.controller;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.util.ArrayMap;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import java.util.WeakHashMap;

import org.miui.animation.FolmeEase;
import org.miui.animation.Folme;
import org.miui.animation.IAnimTarget;
import org.miui.animation.IHoverStyle;
import org.miui.animation.ViewHoverListener;
import org.miui.animation.ViewTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.internal.AnimValueUtils;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;
import org.miui.folme.R;

/**
 * @hide
 */
public class FolmeHover extends FolmeBase implements IHoverStyle {

    private static final String ALIAS_HOVER_ENTER = "hoverEnter";
    private static final String ALIAS_HOVER_EXIT = "hoverExit";
    private static final float DEFAULT_SCALE = 1.15f;
    private static final int SCALE_DIS = 6 * 2;
    private static final float DEFAULT_CORNER = 0.5f;
    private static final int CORNER_DIS = 36;

    private static WeakHashMap<View, FolmeHover.InnerViewHoverListener> sHoverRecord = new WeakHashMap<>();

    private float mTranslateDist = Float.MAX_VALUE;

    private AnimConfig mMoveConfig = new AnimConfig()
            .setEase(FolmeEase.spring(0.9f, 0.4f));

    private AnimConfig mEnterConfig = new AnimConfig();
    private AnimConfig mExitConfig = new AnimConfig();

    private Map<IHoverStyle.HoverType, Boolean> mScaleSetMap = new ArrayMap<>();
    private Map<IHoverStyle.HoverType, Boolean> mTranslationSetMap = new ArrayMap<>();
    private HoverEffect mCurrentEffect = HoverEffect.NORMAL;
    private boolean mIsSetAutoTranslation = false;

    private boolean mSetTint;
    private boolean mClearTint = false;

    private boolean mIsEnter;
    private int[] mLocation = new int[2];
    private float mRadius = 0;
    private int mTargetWidth = 0;
    private int mTargetHeight = 0;

    //该成员变量用于判断hoverView初始时是否设置了TranslationX.
    // TODO 后续如果Y轴出现此类问题，需要添加上额外的TranslationY属性
    private float mExtraTranslationX = 0;

    private WeakReference<View> mHoverView;
    private WeakReference<View> mChildView;
    private WeakReference<View> mParentView;

    private String HoverMoveType = "MOVE";

    private TransitionListener mDefListener = new TransitionListener() {
        @Override
        public void onBegin(Object toTag, Collection<UpdateInfo> updateList) {
            if (toTag.equals(HoverType.ENTER)) {
                AnimState.alignState(mState.getState(HoverType.EXIT), updateList);
            }
        }
    };

    public FolmeHover(IAnimTarget... targets) {
        super(targets);
        initDist(targets.length > 0 ? targets[0] : null);
        mState.addState(new AnimState(HoverType.ENTER, ALIAS_HOVER_ENTER));
        mState.addState(new AnimState(HoverType.EXIT, ALIAS_HOVER_EXIT));
        updateHoverState(mCurrentEffect);

        mEnterConfig.setEase(FolmeEase.spring(0.99f, 0.6f));
        mEnterConfig.addListeners(mDefListener);

        mExitConfig.setEase(FolmeEase.spring(0.99f, 0.4f))
                .setSpecial(ViewProperty.ALPHA,
                        FolmeEase.spring(0.9f, 0.2f));
    }

    private void setAutoScale() {
        mScaleSetMap.put(HoverType.ENTER, true);
        mScaleSetMap.put(HoverType.EXIT, true);
        mState.getState(HoverType.EXIT)
                .add(ViewProperty.SCALE_X, 1f)
                .add(ViewProperty.SCALE_Y, 1f);
    }

    private void setAutoTranslation() {
        mIsSetAutoTranslation = true;
        mTranslationSetMap.put(HoverType.ENTER, true);
        mTranslationSetMap.put(HoverType.EXIT, true);
        mState.getState(HoverType.EXIT)
                .add(ViewProperty.TRANSLATION_X, 0f)
                .add(ViewProperty.TRANSLATION_Y, 0f);
    }

    private void setAutoRound() {

    }

    private void setTintColor() {
        if (mSetTint || mClearTint) {
            return;
        }
        int tintColor = Color.argb((int) (255 * 0.06f), 0, 0, 0);
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            View view = (View) target;
            int colorRes = R.color.miuix_folme_color_hover_tint;
            tintColor = view.getResources().getColor(colorRes);
        }
        FloatProperty propFg = ViewPropertyExt.FOREGROUND;
        mState.getState(HoverType.ENTER).add(propFg, tintColor);
        mState.getState(HoverType.EXIT).add(propFg, 0);
    }

//    @Override
//    public IHoverStyle setChildView(View child) {
//        View childView = mChildView != null ? mChildView.get() : null;
//        if (child == childView) {
//            return this;
//        }
//        mChildView = new WeakReference<>(child);
//        return this;
//    }

    @Override
    public IHoverStyle setParentView(View parent) {
        View parentView = mParentView != null ? mParentView.get() : null;
        if (parent == parentView) {
            return this;
        }
        mParentView = new WeakReference<>(parent);
        return this;
    }

    @Override
    public IHoverStyle setAlpha(float alpha, HoverType... type) {
        mState.getState(getType(type)).add(ViewProperty.ALPHA, alpha);
        return this;
    }

    @Override
    public IHoverStyle setScale(float scale, HoverType... type) {
        HoverType relType = getType(type);
        mScaleSetMap.put(relType, true);
        mState.getState(relType)
                .add(ViewProperty.SCALE_X, scale)
                .add(ViewProperty.SCALE_Y, scale);
        return this;
    }

    @Override
    public IHoverStyle setTranslate(float translate, HoverType... type) {
        mIsSetAutoTranslation = false;
        HoverType relType = getType(type);
        mTranslationSetMap.put(relType, true);
        mState.getState(relType)
                .add(ViewProperty.TRANSLATION_X, translate)
                .add(ViewProperty.TRANSLATION_Y, translate);
        return this;
    }

    @Override
    public IHoverStyle setCorner(float radius) {
        mRadius = radius;
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            ((View) target).setTag(org.miui.animation.R.id.miuix_animation_tag_view_hover_corners, radius);
        }
        return this;
    }

    @Override
    public IHoverStyle setTint(int color) {
        mSetTint = true;
        mClearTint = color == 0 ? true : false;
        mState.getState(HoverType.ENTER).add(ViewPropertyExt.FOREGROUND, color);
        return this;
    }

    @Override
    public IHoverStyle setTint(float a, float r, float g, float b) {
        return setTint(Color.argb((int) (a * 255),
                (int) (r * 255), (int) (g * 255), (int) (b * 255)));
    }

    @Override
    public IHoverStyle setBackgroundColor(float a, float r, float g, float b) {
        return setBackgroundColor(Color.argb((int) (a * 255),
                (int) (r * 255), (int) (g * 255), (int) (b * 255)));
    }

    @Override
    public IHoverStyle setBackgroundColor(int color) {
        FloatProperty propBg = ViewPropertyExt.BACKGROUND;
        mState.getState(HoverType.ENTER).add(propBg, color);
        mState.getState(HoverType.EXIT).add(propBg,
                (int) AnimValueUtils.getValueOfTarget(mState.getTarget(), propBg, 0));
        return this;
    }

    private void clearScale() {
        if (isScaleSet(HoverType.ENTER)) {
            mState.getState(HoverType.ENTER).remove(ViewProperty.SCALE_X);
            mState.getState(HoverType.ENTER).remove(ViewProperty.SCALE_Y);
        }
        if (isScaleSet(HoverType.EXIT)) {
            mState.getState(HoverType.EXIT).remove(ViewProperty.SCALE_X);
            mState.getState(HoverType.EXIT).remove(ViewProperty.SCALE_Y);
        }
        mScaleSetMap.clear();
    }

    private void clearTranslation() {
        mIsSetAutoTranslation = false;
        if (isTranslationSet(HoverType.ENTER)) {
            mState.getState(HoverType.ENTER).remove(ViewProperty.TRANSLATION_X);
            mState.getState(HoverType.ENTER).remove(ViewProperty.TRANSLATION_Y);
        }
        if (isTranslationSet(HoverType.EXIT)) {
            mState.getState(HoverType.EXIT).remove(ViewProperty.TRANSLATION_X);
            mState.getState(HoverType.EXIT).remove(ViewProperty.TRANSLATION_Y);
        }
        mTranslationSetMap.clear();
    }

    private void clearRound() {

    }

    @Override
    public IHoverStyle clearTintColor() {
        mClearTint = true;
        FloatProperty propFg = ViewPropertyExt.FOREGROUND;
        mState.getState(HoverType.ENTER).remove(propFg);
        mState.getState(HoverType.EXIT).remove(propFg);
        return this;
    }

    @Override
    public IHoverStyle setTintMode(int mode) {
        mEnterConfig.setTintMode(mode);
        mExitConfig.setTintMode(mode);
        return this;
    }

    @Override
    public IHoverStyle setEffect(HoverEffect effect) {
        updateHoverState(effect);
        return this;
    }

    @Override
    public void handleHoverOf(View view, AnimConfig... config) {
        doHandleHoverOf(view, config);
    }

    private void doHandleHoverOf(final View view, final AnimConfig... config) {
        handleViewHover(view, config);
        if (setHoverView(view)) {
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("+ doHandleHoverOf->handleViewHover for " + view);
            }
        }
    }

    private void updateHoverState(HoverEffect effect) {
        switch (effect) {
            case NORMAL:
                if (mCurrentEffect == HoverEffect.FLOATED) {
                    clearScale();
                    clearTranslation();
                } else if (mCurrentEffect == HoverEffect.FLOATED_WRAPPED) {
                    clearScale();
                    clearTranslation();
                    clearRound();
                }
                setTintColor();
                mCurrentEffect = effect;
                break;
            case FLOATED:
                if (mCurrentEffect == HoverEffect.FLOATED_WRAPPED) {
                    clearRound();
                }
                setTintColor();
                setAutoScale();
                setAutoTranslation();
                mCurrentEffect = effect;
                break;
            case FLOATED_WRAPPED:
                if (mCurrentEffect == HoverEffect.NORMAL || mCurrentEffect == HoverEffect.FLOATED) {
                    clearTintColor();
                }
                setAutoScale();
                setAutoTranslation();
                setAutoRound();
                mCurrentEffect = effect;
                break;
        }
    }

    private boolean setHoverView(View view) {
        View hoverView = mHoverView != null ? mHoverView.get() : null;
        if (hoverView == view) {
            return false;
        }
        mHoverView = new WeakReference<>(view);
        return true;
    }

    // handle touch event of normal view
    private void handleViewHover(final View view, final AnimConfig... config) {
        InnerViewHoverListener hoverListener = sHoverRecord.get(view);
        if (hoverListener == null) {
            hoverListener = new InnerViewHoverListener();
            sHoverRecord.put(view, hoverListener);
        }
        view.setOnHoverListener(hoverListener);
        hoverListener.addHover(this, config);
    }


    private static class InnerViewHoverListener implements View.OnHoverListener {
        private WeakHashMap<FolmeHover, AnimConfig[]> mHoverMap = new WeakHashMap<>();

        void addHover(FolmeHover folmeHover, AnimConfig... configs) {
            mHoverMap.put(folmeHover, configs);
        }

        boolean removeHover(FolmeHover folmeHover) {
            mHoverMap.remove(folmeHover);
            return mHoverMap.isEmpty();
        }

        @Override
        public boolean onHover(View view, MotionEvent event) {
            for (Map.Entry<FolmeHover, AnimConfig[]> entry : mHoverMap.entrySet()) {
                FolmeHover folmeHover = entry.getKey();
                AnimConfig[] configs = entry.getValue();
                if (event.getAction() == MotionEvent.ACTION_HOVER_ENTER && (getHoverTranslationXTag(view) != folmeHover.mExtraTranslationX )) {
                    folmeHover.mExtraTranslationX = getHoverTranslationXTag(view);
                }
                folmeHover.handleMotionEvent(view, event, configs);
            }
            return false;
        }

        private float getHoverTranslationXTag(View view) {
            if (view.getTag(R.id.miuix_animation_tag_hover_set_translation_x) instanceof Float) {
                return (float) view.getTag(R.id.miuix_animation_tag_hover_set_translation_x);
            }
            return 0f;
        }

    }

    private void handleMotionEvent(View view, MotionEvent event, AnimConfig... config) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_HOVER_ENTER:
                onEventEnter(event, config);
                if (view instanceof ViewHoverListener) {
                    ((ViewHoverListener) view).onEnterHover();
                }
                break;
            case MotionEvent.ACTION_HOVER_MOVE:
                onEventMove(view, event, config);
                if (view instanceof ViewHoverListener) {
                    ((ViewHoverListener) view).onMoveHover();
                }
                break;
            case MotionEvent.ACTION_HOVER_EXIT:
                onEventExit(event, config);
                if (view instanceof ViewHoverListener) {
                    ((ViewHoverListener) view).onExitHover();
                }
                break;
            default:
                break;
        }
    }

    private void onEventEnter(MotionEvent event, AnimConfig... config) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeHover.onEventEnter->hoverEnter " + event.getAction());
        }
        hoverEnter(event, config);
    }

    private void onEventMove(View view, MotionEvent event, AnimConfig... config) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeHover.onEventMove event " + event);
        }
        if (mIsEnter) {
            if (view != null && isTranslationSet(HoverType.ENTER) && mIsSetAutoTranslation) {
                actualTranslateDist(view, event);
            }
        }
    }

    private void onEventExit(MotionEvent event, AnimConfig... config) {
        if (mIsEnter) {
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("FolmeHover.onEventExit hoverExit");
            }
            hoverExit(event, config);
            resetTouchStatus();
        }
    }

    private void resetTouchStatus() {
        mIsEnter = false;
    }

    static boolean isOnHoverView(View view, int[] location, MotionEvent event) {
        if (view != null) {
            int x = (int) event.getX();
            int y = (int) event.getY();
            return x >= 0 && x <= view.getWidth()
                    && y >= 0 && y <= view.getHeight();
        }
        return true;
    }

    @Override
    public void ignoreHoverOf(View view) {
        InnerViewHoverListener hoverListener = sHoverRecord.get(view);
        if (hoverListener != null && hoverListener.removeHover(this)) {
            sHoverRecord.remove(view);
        }
    }

    @Override
    public void onMotionEventEx(View view, MotionEvent event, AnimConfig... config) {
        handleMotionEvent(view, event, config);
    }

    @Override
    public void onMotionEvent(MotionEvent event) {
        handleMotionEvent(null, event);
    }

    @Override
    public void hoverEnter(AnimConfig... config) {
        hoverEnterAuto(mIsSetAutoTranslation, config);
    }

    private void hoverEnterAuto(boolean noTranslation, AnimConfig... config) {
        mIsSetAutoTranslation = noTranslation;
        mIsEnter = true;
        if (mCurrentEffect == HoverEffect.FLOATED_WRAPPED) {
            View hoverView = mHoverView != null ? mHoverView.get() : null;
            if (hoverView != null) {
                setMagicView(hoverView, true);
                setWrapped(hoverView, true);

            }
        }
        if (isHideHover()) {
            setMagicView(true);
            setPointerHide(true);
        }
        setCorner(mRadius);
        setTintColor();
        AnimConfig[] configArray = getEnterConfig(config);
        AnimState state = mState.getState(HoverType.ENTER);
        if (!isScaleSet(HoverType.ENTER)) {
            IAnimTarget target = mState.getTarget();
            float maxSize = Math.max(target.getValue(ViewProperty.WIDTH),
                    target.getValue(ViewProperty.HEIGHT));
            float scaleValue = Math.min((maxSize + SCALE_DIS) / maxSize, DEFAULT_SCALE);
            state.add(ViewProperty.SCALE_X, scaleValue)
                    .add(ViewProperty.SCALE_Y, scaleValue);
        }

        if (mParentView != null) {
            Folme.useAt(mParentView.get())
                    .state()
                    .add(ViewProperty.SCALE_X, 1f)
                    .add(ViewProperty.SCALE_Y, 1f)
                    .to(configArray);
        }
        mState.to(state, configArray);
    }

    private void hoverEnterToolType(int toolType, AnimConfig... config) {
        if(toolType == MotionEvent.TOOL_TYPE_FINGER || toolType == MotionEvent.TOOL_TYPE_MOUSE ||
                toolType == MotionEvent.TOOL_TYPE_UNKNOWN) {
            hoverEnter(config);
        } else if(toolType == MotionEvent.TOOL_TYPE_ERASER || toolType == MotionEvent.TOOL_TYPE_STYLUS) {
            hoverEnterAuto(false, config);
        }
    }

    @Override
    public void hoverEnter(MotionEvent event, AnimConfig... config) {
        hoverEnterToolType(event.getToolType(0), config);
    }

    @Override
    public void hoverMove(View view, MotionEvent event, AnimConfig... config) {
        onEventMove(view, event, config);
    }

    @Override
    public void hoverExit(MotionEvent event, AnimConfig... config) {
        if (mParentView != null && !isOnHoverView(mHoverView.get(), mLocation, event)) {
            Folme.useAt(mParentView.get()).hover().hoverEnter(mEnterConfig);
        }
        if (isTranslationSet(HoverType.EXIT) && mIsSetAutoTranslation) {
            mState.getState(HoverType.EXIT)
                    .add(ViewProperty.TRANSLATION_X, mExtraTranslationX)
                    .add(ViewProperty.TRANSLATION_Y, 0f);
        }
        hoverExit(config);
    }

    @Override
    public void hoverExit(AnimConfig... config) {
        AnimConfig[] configArray = getExitConfig(config);
        mState.to(mState.getState(HoverType.EXIT), configArray);
    }

    @Override
    public void setHoverEnter() {
        setTintColor();
        mState.setTo(HoverType.ENTER);
    }

    @Override
    public void setHoverExit() {
        mState.setTo(HoverType.EXIT);
    }

    @Override
    public boolean isMagicView() {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            return isMagicView((View) target);
        }
        return false;
    }

    @Override
    public void setMagicView(boolean isMagicView) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setMagicView((View) target, isMagicView);
        }
    }

    @Override
    public void setWrapped(boolean isWrapped) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setWrapped((View) target, isWrapped);
        }
    }

    @Override
    public boolean isWrapped() {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            return isWrapped((View) target);
        }
        return false;
    }

    @Override
    public void setPointerHide(boolean isPointerHide) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setPointerHide((View) target, isPointerHide);
        }
    }

    @Override
    public void setPointerShape(Bitmap pointerShape) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setPointerShape((View) target, pointerShape);
        }
    }

    @Override
    public void setPointerShapeType(int pointerShapeType) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setPointerShapeType((View) target, pointerShapeType);
        }
    }

    @Override
    public int getPointerShapeType() {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            return getPointerShapeType((View) target);
        }
        return -1;
    }

    @Override
    public void setHotXOffset(int xOffset) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setHotXOffset((View) target, xOffset);
        }
    }

    @Override
    public void setHotYOffset(int yOffset) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setHotYOffset((View) target, yOffset);
        }
    }

    @Override
    public void addMagicPoint(Point magicPoint) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            addMagicPoint((View) target, magicPoint);
        }
    }

    @Override
    public void clearMagicPoint() {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            clearMagicPoint((View) target);
        }
    }

    @Override
    public int getFeedbackColor() {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            return getFeedbackColor((View) target);
        }
        return -1;
    }

    @Override
    public void setFeedbackColor(int feedbackColor) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setFeedbackColor((View) target, feedbackColor);
        }
    }

    @Override
    public float getFeedbackRadius() {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            return getFeedbackRadius((View) target);
        }
        return -1f;
    }

    @Override
    public void setFeedbackRadius(float feedbackRadius) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            setFeedbackRadius((View) target, feedbackRadius);
        }
    }

    private boolean isScaleSet(HoverType type) {
        return Boolean.TRUE.equals(mScaleSetMap.get(type));
    }

    private boolean isTranslationSet(HoverType type) {
        return Boolean.TRUE.equals(mTranslationSetMap.get(type));
    }

    private IHoverStyle.HoverType getType(IHoverStyle.HoverType... type) {
        return type.length > 0 ? type[0] : HoverType.ENTER;
    }

    @Override
    public void clean() {
        super.clean();
        mScaleSetMap.clear();
        if (mHoverView != null) {
            resetView(mHoverView);
            mHoverView = null;
        }
        if (mChildView != null) {
            resetView(mChildView);
            mChildView = null;
        }
        if (mParentView != null) {
            resetView(mParentView);
            mParentView = null;
        }
    }

    private float perFromVal(float val, float from, float to) {
        return (val - from) / (to - from);
    }

    private float valFromPer(float per, float from, float to) {
        return from + (to - from) * per;
    }

    private void initDist(IAnimTarget target) {
        View view = target instanceof ViewTarget ? ((ViewTarget) target).getTargetObject() : null;
        if (view != null) {
            float maxSize = Math.max(target.getValue(ViewProperty.WIDTH),
                    target.getValue(ViewProperty.HEIGHT));
            float scaleValue = Math.min((maxSize + SCALE_DIS) / maxSize, DEFAULT_SCALE);
            int gravityEdge = 20;
            mTargetWidth = view.getWidth();
            mTargetHeight = view.getHeight();
            int gravityW = mTargetWidth - gravityEdge * 2;
            int gravityH = mTargetHeight - gravityEdge * 2;

            float wPer = perFromVal(gravityW, 0, 360);
            wPer = Math.max(0, Math.min(1, wPer));
            float ox = valFromPer(wPer, 15, 0);
            ox = Math.min(15, ox);

            float hPer = perFromVal(gravityH, 0, 360);
            hPer = Math.max(0, Math.min(1, hPer));
            float oy = valFromPer(hPer, 15, 0);
            oy = Math.min(15, oy);
            mTranslateDist = scaleValue == 1 ? 0 : Math.min(ox, oy);

            if (mTargetWidth == mTargetHeight && mTargetWidth < 100 && mTargetHeight < 100) {
                setCorner((int) (mTargetWidth * DEFAULT_CORNER));
            } else {
                setCorner(CORNER_DIS);
            }
        }
    }

    private void actualTranslateDist(View view, MotionEvent event) {
        view.getLocationInWindow(mLocation);

        float curX = mLocation[0] + event.getX();
        float curY = mLocation[1] + event.getY();

        float curViewCenterX = mLocation[0] + view.getWidth() * 0.5f;
        float curViewCenterY = mLocation[1] + view.getHeight() * 0.5f;
        float ox = (curX - curViewCenterX) / view.getWidth();
        float oy = (curY - curViewCenterY) / view.getHeight();

        ox = Math.max(-1, Math.min(1, ox));
        oy = Math.max(-1, Math.min(1, oy));

        ox *= mTranslateDist == Float.MAX_VALUE ? 1 : mTranslateDist;
        oy *= mTranslateDist == Float.MAX_VALUE ? 1 : mTranslateDist;

        AnimState state = mState.getState(HoverMoveType)
                .add(ViewProperty.TRANSLATION_X, ox + mExtraTranslationX)
                .add(ViewProperty.TRANSLATION_Y, oy);
        mState.to(state, mMoveConfig);
    }

    private View resetView(WeakReference<View> viewHolder) {
        View view = viewHolder.get();
        if (view != null) {
            view.setOnHoverListener(null);
        }
        return view;
    }

    private AnimConfig[] getEnterConfig(AnimConfig... config) {
        return CommonUtils.mergeArray(config, mEnterConfig);
    }

    private AnimConfig[] getExitConfig(AnimConfig... config) {
        return CommonUtils.mergeArray(config, mExitConfig);
    }

    public boolean isHideHover() {
        return mTargetWidth < 100 && mTargetHeight < 100 &&
                (!mIsSetAutoTranslation ||
                        (mIsSetAutoTranslation && (mCurrentEffect == HoverEffect.FLOATED ||
                                mCurrentEffect == HoverEffect.FLOATED_WRAPPED)));
    }

    private static boolean isMagicView(View view) {
        try {
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("isMagicView");
            return (boolean) sGet.invoke(view);
        } catch (Exception e) {
            Log.e("", "isMagicView failed , e:" + e.toString());
        }
        return false;
    }

    private static void setMagicView(View view, boolean isMagicView) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    boolean.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setMagicView", parameterTypes);
            sGet.invoke(view, isMagicView);
        } catch (Exception e) {
            Log.e("", "setMagicView failed , e:" + e.toString());
        }
    }

    private static void setWrapped(View view, boolean isWrapped) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    boolean.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setWrapped", parameterTypes);
            sGet.invoke(view, isWrapped);
        } catch (Exception e) {
            Log.e("", "setWrapped failed , e:" + e.toString());
        }
    }

    private static boolean isWrapped(View view) {
        try {
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("isWrapped");
            return (boolean) sGet.invoke(view);
        } catch (Exception e) {
            Log.e("", " isWrapped failed , e:" + e.toString());
        }
        return false;
    }

    private static void setPointerHide(View view, boolean isPointerHide) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    boolean.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setPointerHide", parameterTypes);
            sGet.invoke(view, isPointerHide);
        } catch (Exception e) {
            Log.e("", "setPointerHide failed , e:" + e.toString());
        }
    }

    private static void setPointerShape(View view, Bitmap pointerShape) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    Bitmap.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setPointerShape", parameterTypes);
            sGet.invoke(view, pointerShape);
        } catch (Exception e) {
            Log.e("", "setPointerShape failed , e:" + e.toString());
        }
    }

    private static void setPointerShapeType(View view, int pointerShapeType) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    int.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setPointerShapeType", parameterTypes);
            sGet.invoke(view, pointerShapeType);
        } catch (Exception e) {
            Log.e("", "setPointerShapeType failed , e:" + e.toString());
        }
    }

    private static int getPointerShapeType(View view) {
        try {
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("getPointerShapeType");
            return (Integer) sGet.invoke(view);
        } catch (Exception e) {
            Log.e("", "getPointerShapeType failed , e:" + e.toString());
        }
        return -1;
    }

    private static void setHotXOffset(View view, int xOffset) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    int.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setHotXOffset", parameterTypes);
            sGet.invoke(view, xOffset);
        } catch (Exception e) {
            Log.e("", "setHotXOffset failed , e:" + e.toString());
        }
    }

    private static void setHotYOffset(View view, int yOffset) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    int.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setHotYOffset", parameterTypes);
            sGet.invoke(view, yOffset);
        } catch (Exception e) {
            Log.e("", "setHotYOffset failed , e:" + e.toString());
        }
    }

    private static void addMagicPoint(View view, Point magicPoint) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    Point.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("addMagicPoint", parameterTypes);
            sGet.invoke(view, magicPoint);
        } catch (Exception e) {
            Log.e("", "addMagicPoint failed , e:" + e.toString());
        }
    }

    private static void clearMagicPoint(View view) {
        try {
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("clearMagicPoint");
            sGet.invoke(view);
        } catch (Exception e) {
            Log.e("", "clearMagicPoint failed , e:" + e.toString());
        }
    }

    private static int getFeedbackColor(View view) {
        try {
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("getFeedbackColor");
            return (Integer) sGet.invoke(view);
        } catch (Exception e) {
            Log.e("", "getFeedbackColor failed , e:" + e.toString());
        }
        return -1;
    }

    private static void setFeedbackColor(View view, int feedbackColor) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    int.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setFeedbackColor", parameterTypes);
            sGet.invoke(view, feedbackColor);
        } catch (Exception e) {
            Log.e("", "setFeedbackColor failed , e:" + e.toString());
        }
    }

    private static float getFeedbackRadius(View view) {
        try {
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("getFeedbackRadius");
            return (Float) sGet.invoke(view);
        } catch (Exception e) {
            Log.e("", "getFeedbackRadius failed , e:" + e.toString());
        }
        return -1f;
    }

    private static void setFeedbackRadius(View view, float feedbackRadius) {
        try {
            Class<?>[] parameterTypes = new Class[]{
                    float.class
            };
            Class<?> forName = Class.forName("android.view.View");
            Method sGet = forName.getMethod("setFeedbackRadius", parameterTypes);
            sGet.invoke(view, feedbackRadius);
        } catch (Exception e) {
            Log.e("", "setFeedbackRadius failed , e:" + e.toString());
        }
    }
}

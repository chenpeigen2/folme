/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.controller;

import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.ArrayMap;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.widget.AbsListView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Map;
import java.util.WeakHashMap;

import org.miui.animation.FolmeEase;
import org.miui.animation.IAnimTarget;
import org.miui.animation.ITouchStyle;
import org.miui.animation.ViewTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.internal.AnimValueUtils;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.styles.ForegroundColorStyle;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LogUtils;
import org.miui.folme.R;

/**
 * @hide
 */
public class FolmeTouch extends FolmeBase implements ITouchStyle {

    private static final String ALIAS_TOUCH_DOWN = "touchDown";
    private static final String ALIAS_TOUCH_UP = "touchUp";
    private static final float DEFAULT_SCALE = 0.9f;
    private static final int SCALE_DIS = 10;

    private static WeakHashMap<View, InnerViewTouchListener> sTouchRecord = new WeakHashMap<>();

    private FolmeFont mFontStyle;
    private int mUpWeight, mDownWeight;

    private View.OnClickListener mClickListener;
    private View.OnLongClickListener mLongClickListener;
    private int mTouchIndex;
    private float mDownX, mDownY;
    private boolean mClickInvoked;

    private boolean mIsDown;
    private Rect mGlobalBoundInWindow = new Rect();
    private Rect mRootGlobalBoundInWindow = new Rect();
    private int[] mLocationInScreen = new int[2];

    private Map<TouchType, Boolean> mScaleSetMap = new ArrayMap<>();

    private WeakReference<View> mTouchView;
    private WeakReference<View> mListView;

    private float mScaleDist;

    private AnimConfig mDownConfig = new AnimConfig();
    private AnimConfig mUpConfig = new AnimConfig();

    private boolean mSetTint;
    private boolean mClearTint = false;
    private boolean mIsNoScale = false;

    private TransitionListener mDefListener = new TransitionListener() {
        @Override
        public void onBegin(Object toTag, Collection<UpdateInfo> updateList) {
            if (toTag.equals(TouchType.DOWN)) {
                //Todo 时机需要提前,极端情况下up动画来不及更新
                AnimState.alignState(mState.getState(TouchType.UP), updateList);
            }
        }
    };

    public FolmeTouch(IAnimTarget... targets) {
        super(targets);
        initScaleDist(targets.length > 0 ? targets[0] : null);

        FloatProperty propScaleX = ViewProperty.SCALE_X;
        FloatProperty propScaleY = ViewProperty.SCALE_Y;
        AnimState upState = new AnimState(TouchType.UP, FolmeTouch.ALIAS_TOUCH_UP);
        upState.add(propScaleX, 1f).add(propScaleY, 1f);
        mState.addState(upState);
        AnimState downState = new AnimState(TouchType.DOWN, FolmeTouch.ALIAS_TOUCH_DOWN);
        mState.addState(downState);

        setTintColor();

        mDownConfig.setEase(FolmeEase.spring(0.99f,0.15f));
        mDownConfig.addListeners(mDefListener);

        mUpConfig.setEase(FolmeEase.spring(0.99f,0.3f))
                .setSpecial(ViewProperty.ALPHA,
                        FolmeEase.spring(0.9f,0.2f));
    }

    private void setTintColor() {
        if (mSetTint || mClearTint) {
            return;
        }
        int tintColor = Color.argb((int)(255 * 0.08f), 0, 0, 0);
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            View view = (View) target;
            int colorRes = R.color.miuix_folme_color_touch_tint;
            tintColor = view.getResources().getColor(colorRes);
        }
        FloatProperty propFg = ViewPropertyExt.FOREGROUND;
        mState.getState(TouchType.DOWN).add(propFg, tintColor);
        mState.getState(TouchType.UP).add(propFg, 0);
    }

    private void initScaleDist(IAnimTarget target) {
        View view = target instanceof ViewTarget ? ((ViewTarget) target).getTargetObject() : null;
        if (view != null) {
            mScaleDist = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                    SCALE_DIS, view.getResources().getDisplayMetrics());
        }
    }

    @Override
    public void clean() {
        super.clean();
        if (mFontStyle != null) {
            mFontStyle.clean();
        }
        mScaleSetMap.clear();
        if (mTouchView != null) {
            resetView(mTouchView);
            mTouchView = null;
        }
        if (mListView != null) {
            View listView  = resetView(mListView);
            if (listView != null) {
                listView.setTag(R.id.miuix_animation_tag_touch_listener, null);
            }
            mListView = null;
        }
        resetTouchStatus();
    }

    private View resetView(WeakReference<View> viewHolder) {
        View view = viewHolder.get();
        if (view != null) {
            view.setOnTouchListener(null);
        }
        return view;
    }

    public void setFontStyle(FolmeFont style) {
        mFontStyle = style;
    }

    @Override
    public ITouchStyle setTintMode(int mode) {
        mDownConfig.setTintMode(mode);
        mUpConfig.setTintMode(mode);
        return this;
    }

    static boolean isOnTouchView(View view, int[] loc, Rect bound, Rect rootBound, MotionEvent event) {
        if (view != null) {
            // 需要考虑分屏和设置分屏等情况，通过获取rootView在屏幕中的位置，
            // 来结合event的rawX和rawY计算出event在当前Window下的坐标
            view.getGlobalVisibleRect(bound);
            View rootView = view.getRootView();
            if (rootView != null) {
                rootView.getLocationOnScreen(loc);
                rootView.getGlobalVisibleRect(rootBound);
            } else {
                view.getLocationOnScreen(loc);
                rootBound.set(bound);
            }
            int xInWindow = (int) event.getRawX() - loc[0];
            int yInWindow = (int) event.getRawY() - loc[1] + rootBound.top;
            return bound.contains(xInWindow, yInWindow);
        }
        return true;
    }

    private boolean setTouchView(View view) {
        View touchView = mTouchView != null ? mTouchView.get() : null;
        if (touchView == view) {
            return false;
        }
        mTouchView = new WeakReference<>(view);
        return true;
    }

    @Override
    public void bindViewOfListItem(final View view, final AnimConfig... config) {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("FolmeTouch.bindViewOfListItem for " + view + " trace:" + LogUtils.getStackTrace(5));
        }
        if (!setTouchView(view)) {
            return;
        }
        CommonUtils.runOnPreDraw(view, new Runnable() {
            @Override
            public void run() {
                bindListView(view, false, config);
            }
        });
    }

    @Override
    public void ignoreTouchOf(View view) {
        InnerViewTouchListener touchListener = sTouchRecord.get(view);
        if (touchListener != null && touchListener.removeTouch(this)) {
            sTouchRecord.remove(view);
        }
    }

    @Override
    public void handleTouchOf(View view, AnimConfig... config) {
        handleTouchOf(view, false, config);
    }

    @Override
    public void handleTouchOf(View view, View.OnClickListener click, AnimConfig... config) {
        doHandleTouchOf(view, click, null,false, config);
    }

    @Override
    public void handleTouchOf(View view, View.OnClickListener click,
            View.OnLongClickListener longClick, AnimConfig... config) {
        doHandleTouchOf(view, click, longClick, false, config);
    }

    @Override
    public void handleTouchOf(View view, boolean clickListenerSet, AnimConfig... config) {
        doHandleTouchOf(view, null, null, clickListenerSet, config);
    }

    @Override
    public void handleNoScaleTouchOf(View view, AnimConfig... config) {
        setNoScale(true);
        handleTouchOf(view, false, config);
    }

    private void doHandleTouchOf(final View view, View.OnClickListener clickListener,
                                 View.OnLongClickListener longClick,
                                 final boolean clickListenerSet, final AnimConfig... config) {
        setClickAndLongClickListener(clickListener, longClick);
        handleViewTouch(view, config);
        Runnable task;
        if (setTouchView(view)) {
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("FolmeTouch.doHandleTouchOf for " + view);
            }
            final boolean isClickable = view.isClickable();
            view.setClickable(true);
            task = new Runnable() {
                @Override
                public void run() {
                    if (!clickListenerSet && bindListView(view, true, config)) {
                        resetViewTouch(view, isClickable);
                    }
                }
            };
            CommonUtils.runOnPreDraw(view, task);
        }
    }

    private void setClickAndLongClickListener(View.OnClickListener click,
            View.OnLongClickListener longClick) {
        View targetView = null;
        IAnimTarget target = mState.getTarget();
        if (target instanceof ViewTarget) {
            targetView = ((ViewTarget) target).getTargetObject();
        }
        if (targetView == null) {
            return;
        }
        if (mClickListener != null && click == null) {
            targetView.setOnClickListener(null);
        } else if (click != null) {
            targetView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    invokeClick(v);
                }
            });
        }
        mClickListener = click;
        if (mLongClickListener != null && longClick == null) {
            targetView.setOnLongClickListener(null);
        } else if (longClick != null) {
            targetView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (!mLongClickInvoked) {
                        invokeLongClick(v);
                        return true;
                    }
                    return false;
                }
            });
        }
        mLongClickListener = longClick;
    }

    private boolean bindListView(View view, boolean setTouchListener, AnimConfig... config) {
        ListViewInfo info;
        if (mState.getTarget() != null && (info = getListViewInfo(view)) != null && info.listView != null) {
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("FolmeTouch.handleListViewTouch for " + view);
            }
            handleListViewTouch(info.listView, view, setTouchListener, config);
            return true;
        }
        return false;
    }

    private static class ListViewInfo {
        AbsListView listView;
        View itemView;
    }

    private ListViewInfo getListViewInfo(View view) {
        ListViewInfo info = new ListViewInfo();
        AbsListView listView = null;
        View itemView = view;
        ViewParent parent = view.getParent();
        while (parent != null) {
            if (parent instanceof AbsListView) {
                listView = (AbsListView) parent;
                break;
            }
            if (parent instanceof View) {
                itemView = (View) parent;
            }
            parent = parent.getParent();
        }
        if (listView != null) {
            mListView = new WeakReference<View>(info.listView);
            info.listView = listView;
            info.itemView = itemView;
        }
        return info;
    }

    public static ListViewTouchListener getListViewTouchListener(AbsListView listView) {
        return (ListViewTouchListener) listView.getTag(R.id.miuix_animation_tag_touch_listener);
    }

    // handle touch event of list item view
    private void handleListViewTouch(AbsListView listView, View touchView,
            boolean setTouchListener, final AnimConfig... config) {
        ListViewTouchListener listener = getListViewTouchListener(listView);
        if (listener == null) {
            listener = new ListViewTouchListener(listView);
            listView.setTag(R.id.miuix_animation_tag_touch_listener, listener);
        }
        if (setTouchListener) {
            listView.setOnTouchListener(listener);
        }
        listener.putListener(touchView, new InnerListViewTouchListener(this, config));
    }

    private static class InnerListViewTouchListener implements View.OnTouchListener {
        private WeakReference<FolmeTouch> mFolmeTouchRef;
        private AnimConfig[] mConfigs;

        InnerListViewTouchListener(FolmeTouch folmeTouch, AnimConfig... configs) {
            mFolmeTouchRef = new WeakReference<>(folmeTouch);
            mConfigs = configs;
        }

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            FolmeTouch folmeTouch = mFolmeTouchRef == null ? null : mFolmeTouchRef.get();
            if (folmeTouch != null) {
                if (event == null) {
                    folmeTouch.onEventUp(mConfigs);
                } else {
                    folmeTouch.handleMotionEvent(v, event, mConfigs);
                }
            }
            return false;
        }
    }

    // handle touch event of normal view
    private void handleViewTouch(final View view, final AnimConfig... config) {
        InnerViewTouchListener touchListener = sTouchRecord.get(view);
        if (touchListener == null) {
            touchListener = new InnerViewTouchListener();
            sTouchRecord.put(view, touchListener);
        }
        view.setOnTouchListener(touchListener);
        touchListener.addTouch(this, config);
    }

    private static class InnerViewTouchListener implements View.OnTouchListener {
        private WeakHashMap<FolmeTouch, AnimConfig[]> mTouchMap = new WeakHashMap<>();

        void addTouch(FolmeTouch folmeTouch, AnimConfig... configs) {
            mTouchMap.put(folmeTouch, configs);
        }

        boolean removeTouch(FolmeTouch folmeTouch) {
            mTouchMap.remove(folmeTouch);
            return mTouchMap.isEmpty();
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            for (Map.Entry<FolmeTouch, AnimConfig[]> entry : mTouchMap.entrySet()) {
                FolmeTouch folmeTouch = entry.getKey();
                AnimConfig[] configs = entry.getValue();
                folmeTouch.handleMotionEvent(view, event, configs);
            }
            return false;
        }
    }

    private void resetViewTouch(View view, boolean isClickable) {
        view.setClickable(isClickable);
        view.setOnTouchListener(null);
    }

    public void onMotionEventEx(View view, MotionEvent event, AnimConfig... config) {
        handleMotionEvent(view, event, config);
    }

    public void onMotionEvent(MotionEvent event) {
        handleMotionEvent(null, event);
    }

    private void onEventDown(AnimConfig... config) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("FolmeTouch.onEventDown");
        }
        mIsDown = true;
        touchDown(config);
    }

    private void onEventMove(MotionEvent event, View view, AnimConfig... config) {
        if (mIsDown) {
            if (!isOnTouchView(view, mLocationInScreen, mGlobalBoundInWindow, mRootGlobalBoundInWindow, event)) {
                touchUp(config);
                resetTouchStatus();
            } else if (mLongClickTask != null && !isInTouchSlop(view, event)) {
                mLongClickTask.stop(this);
            }
        }
    }

    private void onEventUp(AnimConfig... config) {
        if (mIsDown) {
            if (LogUtils.isLogMainEnabled()) {
                LogUtils.debug("FolmeTouch.onEventUp");
            }
            touchUp(config);
            resetTouchStatus();
        }
    }

    private void resetTouchStatus() {
        if (mLongClickTask != null) {
            mLongClickTask.stop(this);
        }
        mIsDown = false;
        mTouchIndex = 0;
        mDownX = 0;
        mDownY = 0;
    }

    private void recordDownEvent(MotionEvent event) {
        if (mClickListener != null || mLongClickListener != null) {
            mTouchIndex = event.getActionIndex();
            mDownX = event.getRawX();
            mDownY = event.getRawY();
            mClickInvoked = false;
            mLongClickInvoked = false;
            startLongClickTask();
        }
    }

    private static final class LongClickTask implements Runnable {

        private WeakReference<FolmeTouch> mTouchRef;

        void start(FolmeTouch touch) {
            IAnimTarget target = touch.mState.getTarget();
            if (target instanceof ViewTarget) {
                View targetView = ((ViewTarget) target).getTargetObject();
                if (targetView != null) {
                    mTouchRef = new WeakReference<>(touch);
                    targetView.postDelayed(this, ViewConfiguration.getLongPressTimeout());
                }
            }
        }

        void stop(FolmeTouch touch) {
            IAnimTarget target = touch.mState.getTarget();
            if (target instanceof ViewTarget) {
                View targetView = ((ViewTarget) target).getTargetObject();
                if (targetView != null) {
                    targetView.removeCallbacks(this);
                }
            }
        }

        @Override
        public void run() {
            FolmeTouch touch = mTouchRef.get();
            IAnimTarget target;
            if (touch != null && (target = touch.mState.getTarget()) instanceof ViewTarget) {
                View targetView = (View) target.getTargetObject();
                if (targetView != null && touch.mLongClickListener != null) {
                    targetView.performLongClick();
                    touch.invokeLongClick(targetView);
                }
            }
        }
    }
    private LongClickTask mLongClickTask;
    private boolean mLongClickInvoked;

    private void startLongClickTask() {
        if (mLongClickListener == null) {
            return;
        }
        if (mLongClickTask == null) {
            mLongClickTask = new LongClickTask();
        }
        mLongClickTask.start(this);
    }

    private void invokeLongClick(View view) {
        if (!mLongClickInvoked) {
            mLongClickInvoked = true;
            mLongClickListener.onLongClick(view);
        }
    }

    private void handleClick(View view, MotionEvent event) {
        if (mIsDown && mClickListener != null && mTouchIndex == event.getActionIndex()) {
            IAnimTarget target = mState.getTarget();
            if (target instanceof ViewTarget && isInTouchSlop(view, event)) {
                View targetView = ((ViewTarget) target).getTargetObject();
                targetView.performClick();
                invokeClick(targetView);
            }
        }
    }

    private void invokeClick(View targetView) {
        if (!mClickInvoked && !mLongClickInvoked) {
            mClickInvoked = true;
            mClickListener.onClick(targetView);
        }
    }

    private boolean isInTouchSlop(View view, MotionEvent event) {
        float x = event.getRawX();
        float y = event.getRawY();
        return CommonUtils.getDistance(mDownX, mDownY, x, y) < CommonUtils.getTouchSlop(view);
    }

    private void handleMotionEvent(View view, MotionEvent event, AnimConfig... config) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                recordDownEvent(event);
                onEventDown(config);
                break;
            case MotionEvent.ACTION_MOVE:
                onEventMove(event, view, config);
                break;
            case MotionEvent.ACTION_UP:
                handleClick(view, event);
            default:
                onEventUp(config);
                break;
        }
    }

    @Override
    public ITouchStyle useVarFont(TextView view, int fontType, int fromFontWeight, int toFontWeight) {
        if (mFontStyle != null) {
            mUpWeight = fromFontWeight;
            mDownWeight = toFontWeight;
            mFontStyle.useAt(view, fontType, fromFontWeight);
        }
        return this;
    }

    @Override
    public ITouchStyle setAlpha(float alpha, TouchType... type) {
        mState.getState(getType(type)).add(ViewProperty.ALPHA, alpha);
        return this;
    }

    @Override
    public ITouchStyle setScale(float scale, TouchType... type) {
        TouchType relType = getType(type);
        mScaleSetMap.put(relType, true);
        mState.getState(relType)
                .add(ViewProperty.SCALE_X, scale)
                .add(ViewProperty.SCALE_Y, scale);
        return this;
    }

    @Override
    public ITouchStyle setNoScale(boolean noScale) {
        mIsNoScale = noScale;
        if (noScale) {
            TouchType relType = getType(TouchType.DOWN);
            mState.getState(relType).remove(ViewProperty.SCALE_X);
            mState.getState(relType).remove(ViewProperty.SCALE_Y);
            relType = getType(TouchType.UP);
            mState.getState(relType).remove(ViewProperty.SCALE_X);
            mState.getState(relType).remove(ViewProperty.SCALE_Y);
        }
        return this;
    }

    private boolean isScaleSet(TouchType type) {
        return Boolean.TRUE.equals(mScaleSetMap.get(type));
    }

    private TouchType getType(TouchType... type) {
        return type.length > 0 ? type[0] : TouchType.DOWN;
    }

    @Override
    public ITouchStyle clearTintColor() {
        mClearTint = true;
        FloatProperty propFg = ViewPropertyExt.FOREGROUND;
        mState.getState(TouchType.DOWN).remove(propFg);
        mState.getState(TouchType.UP).remove(propFg);
        return this;
    }

    @Override
    public ITouchStyle setTouchRect(RectF touchRect, TouchRectGravity rectGravity) {
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect, touchRect);
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect_gravity, rectGravity);
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect_location_mode,
                ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_RELATIVE);
        return this;
    }

    @Override
    public ITouchStyle setTouchPadding(float left, float top, float right, float bottom) {
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_padding_rect, new RectF(left, top, right, bottom));
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect_location_mode,
                ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_PADDING);
        return this;
    }

    @Override
    public ITouchStyle setTouchRadius(float Radius) {
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_corners, Radius);
        return this;
    }

    @Override
    public ITouchStyle setTouchRadius(float topLeftRadius, float topRightRadius, float bottomRightRadius, float bottomLeftRadius) {
        setTargetValue(org.miui.animation.R.id.miuix_animation_tag_view_touch_corners, new RectF(topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius));
        return this;
    }

    @Override
    public ITouchStyle setTint(int color) {
        mSetTint = true;
        mClearTint = color == 0 ? true : false;
        mState.getState(TouchType.DOWN).add(ViewPropertyExt.FOREGROUND, color);
        return this;
    }

    @Override
    public ITouchStyle setTint(float a, float r, float g, float b) {
        return setTint(Color.argb((int) (a * 255),
                (int) (r * 255), (int)(g * 255), (int)(b * 255)));
    }

    @Override
    public ITouchStyle setBackgroundColor(int color) {
        FloatProperty propBg = ViewPropertyExt.BACKGROUND;
        mState.getState(TouchType.DOWN).add(propBg, color);
        mState.getState(TouchType.UP).add(propBg,
                (int) AnimValueUtils.getValueOfTarget(mState.getTarget(), propBg, 0));
        return this;
    }

    @Override
    public ITouchStyle setBackgroundColor(float a, float r, float g, float b) {
        return setBackgroundColor(Color.argb((int) (a * 255),
                (int) (r * 255), (int)(g * 255), (int)(b * 255)));
    }

    @Override
    public void touchDown(AnimConfig... config) {
        setHoverCorner(0f);
        setTintColor();
        AnimConfig[] configArray = getDownConfig(config);
        if (mFontStyle != null) {
            mFontStyle.to(mDownWeight, configArray);
        }
        AnimState state = mState.getState(TouchType.DOWN);
        if (!isScaleSet(TouchType.DOWN) && !mIsNoScale) {
            IAnimTarget target = mState.getTarget();
            float maxSize = Math.max(target.getValue(ViewProperty.WIDTH),
                    target.getValue(ViewProperty.HEIGHT));
            float scaleValue = Math.max((maxSize - mScaleDist) / maxSize, DEFAULT_SCALE);
            state.add(ViewProperty.SCALE_X, scaleValue)
                    .add(ViewProperty.SCALE_Y, scaleValue);
        }
        mState.to(state, configArray);
    }

    @Override
    public void touchUp(AnimConfig... config) {
        AnimConfig[] configArray = getUpConfig(config);
        if (mFontStyle != null) {
            mFontStyle.to(mUpWeight, configArray);
        }
        mState.to(mState.getState(TouchType.UP), configArray);
    }

    @Override
    public void cancel() {
        super.cancel();
        if (mFontStyle != null) {
            mFontStyle.cancel();
        }
    }

    @Override
    public void setTouchDown() {
        setTintColor();
        mState.setTo(TouchType.DOWN);
    }

    @Override
    public void setTouchUp() {
        mState.setTo(TouchType.UP);
    }

    private AnimConfig[] getDownConfig(AnimConfig... config) {
        return CommonUtils.mergeArray(config, mDownConfig);
    }

    private AnimConfig[] getUpConfig(AnimConfig... config) {
        return CommonUtils.mergeArray(config, mUpConfig);
    }

    private void setTargetValue(int animationId, Object obj) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            ((View) target).setTag(animationId, obj);
        }
    }

    private void setHoverCorner(float radius) {
        Object target = mState.getTarget().getTargetObject();
        if (target instanceof View) {
            ((View) target).setTag(org.miui.animation.R.id.miuix_animation_tag_view_hover_corners, radius);
        }
    }
}

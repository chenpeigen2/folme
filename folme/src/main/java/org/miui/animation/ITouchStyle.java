/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation;

import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.IntRange;

import org.miui.animation.base.AnimConfig;

public interface ITouchStyle extends IStateContainer {

    enum TouchType {
        UP, DOWN
    }

    enum TouchMode {
        NORMAL, ROUND_CORNERS
    }

    enum TouchRectGravity {
        TOP_LEFT, TOP_CENTER, CENTER_LEFT, CENTER_IN_PARENT
    }
    ITouchStyle setAlpha(float alpha, TouchType... type);
    ITouchStyle setScale(float scale, TouchType... type);
    ITouchStyle setNoScale(boolean noScale);

    ITouchStyle setTint(int color);
    ITouchStyle setTint(float a, float r, float g, float b);
    ITouchStyle setBackgroundColor(float a, float r, float g, float b);
    ITouchStyle setBackgroundColor(int color);
    ITouchStyle clearTintColor();

    //看反馈，如果有需要这部分接口可以打开
    ITouchStyle setTouchRect(RectF touchRect, TouchRectGravity rectGravity);
    ITouchStyle setTouchPadding(float left, float top, float right, float bottom);
    ITouchStyle setTouchRadius(float Radius);
    ITouchStyle setTouchRadius(float topLeftRadius, float topRightRadius, float bottomRightRadius, float bottomLeftRadius);

    /**
     * set tint mode
     *
     * @param tintMode View blackening strategy and mode , There are specific strategies as follows <p><p/>
     *                 {@link AnimConfig#TINT_AUTO #AnimConfig.AUTO}:默认的压黑策略，高端机器使用AnimConfig.TINT_ALPHA；低端机器使用AnimConfig.TINT_OPAQUE<p>
     *                 {@link AnimConfig#TINT_ALPHA #AnimConfig.TINT_ALPHA}:压黑不关注view的透明度，可以理解为直接给View增加一个前景色蒙层<p>
     *                 {@link AnimConfig#TINT_OPAQUE #AnimConfig.TINT_OPAQUE}：压黑关注view的透明度，可以理解为根据View各个像素的透明度增加一个对应透明度的前景色蒙层,
     *                 相对于AnimConfig.TINT_ALPHA,多了一个矩阵变换，相对节约了时间和性能。缺点是当view有半透明背景的时候容易看不清楚，这一点需要注意<p>
     *                 {@link AnimConfig#TINT_REGION_USER_DEFINED #AnimConfig.TINT_REGION_USER_DEFINED}：新增加的一笔优化，主要针对pad控件压黑和大卡片滑动场景做的优化，
     *                 详见使用文档：https://xiaomi.f.mioffice.cn/docs/dock4uNWjUXOryrjtOpmeFLrXMe#<p>
     */
    ITouchStyle setTintMode(@IntRange(from = AnimConfig.TINT_AUTO, to = AnimConfig.TINT_REGION_USER_DEFINED) int tintMode);

    ITouchStyle useVarFont(TextView view, int fontType, int fromFontWeight, int toFontWeight);

    void handleTouchOf(View view, AnimConfig... config);
    void handleTouchOf(View view, View.OnClickListener click, AnimConfig... config);
    void handleTouchOf(View view, View.OnClickListener click, View.OnLongClickListener longClick,
            AnimConfig... config);
    void handleTouchOf(View view, boolean clickListenerSet, AnimConfig... config);
    void handleNoScaleTouchOf(View view, AnimConfig... config);
    void ignoreTouchOf(View view);

    void bindViewOfListItem(View itemView, AnimConfig... config);

    void onMotionEventEx(View view, MotionEvent event, AnimConfig... config);
    void onMotionEvent(MotionEvent event);

    void touchDown(AnimConfig... config);
    void touchUp(AnimConfig... config);
    void setTouchDown();
    void setTouchUp();
}

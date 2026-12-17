/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation;

import android.graphics.Bitmap;
import android.graphics.Point;
import android.view.MotionEvent;
import android.view.View;

import org.miui.animation.base.AnimConfig;

public interface IHoverStyle extends IStateContainer {

    enum HoverType {
        ENTER, EXIT
    }

    enum HoverEffect {
        NORMAL, FLOATED, FLOATED_WRAPPED
    }

//    IHoverStyle setChildView(View child);
    IHoverStyle setParentView(View child);
    IHoverStyle setAlpha(float alpha, HoverType... type);
    IHoverStyle setScale(float scale, HoverType... type);
    IHoverStyle setTranslate(float translate, HoverType... type);
    IHoverStyle setCorner(float radius);
    IHoverStyle setTint(int color);
    IHoverStyle setTint(float a, float r, float g, float b);
    IHoverStyle setBackgroundColor(float a, float r, float g, float b);
    IHoverStyle setBackgroundColor(int color);
    IHoverStyle clearTintColor();

    /**
     * set tint mode
     * @param tintMode AnimConfig.TINT_ALPHA or AnimConfig.TINT_OPAQUE
     */
    IHoverStyle setTintMode(int tintMode);
    IHoverStyle setEffect(HoverEffect effect);

    void handleHoverOf(View view, AnimConfig... config);
    void ignoreHoverOf(View view);

    void onMotionEventEx(View view, MotionEvent event, AnimConfig... config);
    void onMotionEvent(MotionEvent event);

    void hoverEnter(AnimConfig... config);
    void hoverEnter(MotionEvent event, AnimConfig... config);
    void hoverMove(View view, MotionEvent event, AnimConfig... config);
    void hoverExit(AnimConfig... config);
    void hoverExit(MotionEvent event, AnimConfig... config);
    void setHoverEnter();
    void setHoverExit();

    //View
    boolean isMagicView();
    void setMagicView(boolean isMagicView);
    void setWrapped(boolean isWrapped);
    boolean isWrapped();
    void setPointerHide(boolean isPointerHide);
    void setPointerShape(Bitmap pointerShape);
    void setPointerShapeType(int pointerShapeType);
    int getPointerShapeType();
    void setHotXOffset(int xOffset);
    void setHotYOffset(int yOffset);
    void addMagicPoint(Point magicPoint);
    void clearMagicPoint();
    int getFeedbackColor();
    void setFeedbackColor(int feedbackColor);
    float getFeedbackRadius();
    void setFeedbackRadius(float feedbackRadius);
}

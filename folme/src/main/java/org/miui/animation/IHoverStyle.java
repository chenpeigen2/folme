package org.miui.animation;

import android.graphics.Bitmap;
import android.graphics.Point;
import android.view.MotionEvent;
import android.view.View;
import org.miui.animation.base.AnimConfig;

/* loaded from: classes2.dex */
public interface IHoverStyle extends IStateContainer {

    public enum HoverEffect {
        NORMAL,
        FLOATED,
        FLOATED_WRAPPED
    }

    public enum HoverType {
        ENTER,
        EXIT
    }

    void addMagicPoint(Point point);

    void clearMagicPoint();

    IHoverStyle clearTintColor();

    int getDarkFeedbackColor();

    int getFeedbackColor();

    float getFeedbackRadius();

    int getPointerShapeType();

    void handleHoverOf(View view, AnimConfig... animConfigArr);

    void hoverEnter(MotionEvent motionEvent, AnimConfig... animConfigArr);

    void hoverEnter(AnimConfig... animConfigArr);

    void hoverExit(MotionEvent motionEvent, AnimConfig... animConfigArr);

    void hoverExit(AnimConfig... animConfigArr);

    void hoverMove(View view, MotionEvent motionEvent, AnimConfig... animConfigArr);

    void ignoreHoverOf(View view);

    boolean isMagicView();

    boolean isWrapped();

    void onMotionEvent(MotionEvent motionEvent);

    void onMotionEventEx(View view, MotionEvent motionEvent, AnimConfig... animConfigArr);

    IHoverStyle setAlpha(float alpha, HoverType... hoverTypeArr);

    IHoverStyle setBackgroundColor(float a, float r, float g, float value);

    IHoverStyle setBackgroundColor(int color);

    IHoverStyle setCorner(float radius);

    void setDarkFeedbackColor(int color);

    IHoverStyle setEffect(HoverEffect hoverEffect);

    void setFeedbackColor(int feedbackColor);

    void setFeedbackRadius(float feedbackRadius);

    void setHotXOffset(int xOffset);

    void setHotYOffset(int yOffset);

    void setHoverEnter();

    void setHoverExit();

    void setMagicView(boolean isMagicView);

    IHoverStyle setParentView(View child);

    void setPointerHide(boolean isPointerHide);

    void setPointerShape(Bitmap bitmap);

    void setPointerShapeType(int pointerShapeType);

    IHoverStyle setScale(float scale, HoverType... hoverTypeArr);

    IHoverStyle setTint(float a, float r, float g, float value);

    IHoverStyle setTint(int color);

    IHoverStyle setTintMode(int tintMode);

    IHoverStyle setTranslate(float translate, HoverType... hoverTypeArr);

    void setWrapped(boolean isWrapped);
}

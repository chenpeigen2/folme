/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation;

import org.miui.animation.base.AnimConfig;

public interface IVisibleStyle extends IStateContainer {

    enum VisibleType {
        SHOW, HIDE
    }

    IVisibleStyle setBound(int left, int top, int width, int height);
    IVisibleStyle setAlpha(float alpha, VisibleType... type);
    IVisibleStyle setScale(float scale, VisibleType... type);
    IVisibleStyle setMove(int moveX, int moveY);
    IVisibleStyle setMove(int moveX, int moveY, VisibleType... type);
    IVisibleStyle setShowDelay(long delay);
    IVisibleStyle useAutoAlpha(boolean useAutoAlpha);
    IVisibleStyle setFlags(long flag);

    void show(AnimConfig... config);
    void hide(AnimConfig... config);
    IVisibleStyle setShow();
    IVisibleStyle setHide();
}

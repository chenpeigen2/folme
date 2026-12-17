package org.miui.animation.controller;

import org.miui.animation.IAnimTarget;
import org.miui.animation.IStateStyle;

/**
 * @hide
 */
public interface IFolmeStateStyle extends IStateStyle {
    IAnimTarget getTarget();
    AnimState getState(Object tag);
    void addState(AnimState state);
}

package org.miui.animation.controller;

import org.miui.animation.IAnimTarget;
import org.miui.animation.IStateStyle;

/* loaded from: classes2.dex */
public interface IFolmeStateStyle extends IStateStyle {
    void addState(AnimState animState);

    AnimState getState(Object tag);

    @Override // org.miui.animation.FolmeStyle
    IAnimTarget getTarget();
}

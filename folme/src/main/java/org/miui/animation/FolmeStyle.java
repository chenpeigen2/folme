package org.miui.animation;

import org.miui.animation.base.AnimConfig;

/* loaded from: classes2.dex */
public interface FolmeStyle extends ICancelableStyle {
    IStateStyle autoSetTo(Object... objArr);

    void clean();

    void end();

    @Deprecated
    IStateStyle fromTo(Object fromTag, Object target, AnimConfig... animConfigArr);

    IAnimTarget getTarget();

    long predictDuration(Object... objArr);

    IStateStyle resetTo(Object tag);

    IStateStyle resetTo(Object target, AnimConfig... animConfigArr);

    IStateStyle resetTo(Object... objArr);

    IStateStyle setFlags(long flags);

    IStateStyle setTo(Object tag);

    IStateStyle setTo(Object target, AnimConfig... animConfigArr);

    IStateStyle setTo(Object... objArr);

    IStateStyle setup(Object target);

    IStateStyle then(Object target, AnimConfig... animConfigArr);

    IStateStyle then(Object... objArr);

    IStateStyle to(Object target, AnimConfig... animConfigArr);

    IStateStyle to(Object... objArr);

    IStateStyle to(AnimConfig... animConfigArr);

    IStateStyle toWithInit(Object... objArr);
}

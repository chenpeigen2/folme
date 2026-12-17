package org.miui.animation.motion;

public abstract class InstantMotion extends BaseMotion implements Motion {
    @Override
    public final double finishTime() {
        return 0;
    }
}

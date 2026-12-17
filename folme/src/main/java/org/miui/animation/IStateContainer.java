package org.miui.animation;

import org.miui.animation.base.AnimConfig;

public interface IStateContainer extends ICancelableStyle {
    void clean();
    void enableDefaultAnim(boolean enable);
    void addConfig(Object tag, AnimConfig... configs);
}

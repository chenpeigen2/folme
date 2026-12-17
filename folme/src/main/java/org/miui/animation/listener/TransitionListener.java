/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.listener;

import java.util.Collection;

public class TransitionListener {

    public TransitionListener() {
        // do nothing
    }

    /**
     * @deprecated
     */
    @Deprecated
    public TransitionListener(long fs) {
        // do nothing
    }

    public void onBegin(Object toTag) {
        // notification for animation of state toTag began
    }

    public void onBegin(Object toTag, Collection<UpdateInfo> updateList) {
        // notification for animation began with updateList
    }

    public void onUpdate(Object toTag, Collection<UpdateInfo> updateList) {
        // do nothing
    }

    public void onCancel(Object toTag) {
        // notification for all animations of state toTag canceled
    }

    public void onComplete(Object toTag) {
        // notification for animation of state toTag completed
    }

}

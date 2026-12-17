package org.miui.animation.internal;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.ListenerNotifier;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.utils.LogUtils;

/**
 * @hide
 */
public class NotifyManager {

    ListenerNotifier mSetToNotifier;
    ListenerNotifier mNotifier;

    IAnimTarget mTarget;

    private AnimConfig mConfig = new AnimConfig();

    public NotifyManager(IAnimTarget target) {
        mTarget = target;
        mSetToNotifier = new ListenerNotifier(target);
        mNotifier = new ListenerNotifier(target);
    }

    public void setToNotify(AnimState state, @Nullable AnimConfigLink configLink) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug( "setTo->setToNotify start");
        }
        if (configLink == null) {
            if (enableLogMain) {
                LogUtils.debug( "setTo->setToNotify warning!! configLink is null, return");
            }
            return;
        }
        Object tag = state.getTag();
        mConfig.copy(state.getConfig());
        configLink.addTo(mConfig);
        if (!mSetToNotifier.addListeners(tag, mConfig)) {
            mConfig.clear();
            return;
        }
        mSetToNotifier.notifyBegin(tag, tag, null);
        if (enableLogMain) {
            LogUtils.debug( "setTo->setToNotify >>> onStart");
        }
        List<UpdateInfo> updates = new ArrayList<>();
        for (UpdateInfo value : mTarget.animManager.mUpdateMap.values()) {
            if (state.contains(value.property)) {
                updates.add(value);
            }
        }
        mSetToNotifier.notifyUpdate(tag, tag, updates);
        if (enableLogMain) {
            LogUtils.debug( "setTo->setToNotify >>> onUpdate updates.size=" + updates.size());
        }
        mSetToNotifier.notifyEndAll(tag, tag);
        if (enableLogMain) {
            LogUtils.debug( "setTo->setToNotify >>> onComplete");
        }
        mSetToNotifier.removeListeners(tag);
        mConfig.clear();
    }

    public ListenerNotifier getNotifier() {
        return mNotifier;
    }
}

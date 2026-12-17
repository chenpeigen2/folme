package org.miui.animation;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.internal.AndroidEngine;
import org.miui.animation.internal.FolmeEngine;
import org.miui.animation.utils.CommonUtils;

public class FolmeFactory {

    public static FolmeEngine getEngine() {
        return AndroidEngine.getInst();
    }

    public static void fromToState(@NonNull final IAnimTarget target,
                                   @Nullable final AnimState from,
                                   @NonNull final AnimState to,
                                   final AnimConfigLink config) {
        FolmeEngine engine = getEngine();
        if (engine == null) {
            Log.w(CommonUtils.TAG, "FolmeEngine:warning! do fromToState in non-ui thread! STOP!");
            return;
        }
        engine.fromTo(target, from, to, config);
    }

    public static void start() {
        AndroidEngine.getInst().start();
    }

    public static void end() {
        AndroidEngine.getInst().end();
    }

    public static void clean(@NonNull final IAnimTarget target) {
        target.post(new Runnable() {
            @Override
            public void run() {
                FolmeEngine engine = getEngine();
                if (engine == null) {
                    Log.w(CommonUtils.TAG, "FolmeEngine:warning! do clean in non-ui thread! STOP!");
                    return;
                }
                if (target.hasFlags(IAnimTarget.FLAT_ONESHOT)) {
                    engine.removeFromOneShot(target);
                }
                target.clean();
            }
        });
    }
}

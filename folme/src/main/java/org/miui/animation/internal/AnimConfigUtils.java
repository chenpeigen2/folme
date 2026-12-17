package org.miui.animation.internal;

import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.utils.EaseManager;

/**
 * @hide
 */
public class AnimConfigUtils {

    private AnimConfigUtils() {}

    static EaseManager.EaseStyle getEase(AnimConfig config, AnimSpecialConfig sc) {
        EaseManager.EaseStyle ease;
        if (sc != null && sc.ease != null && sc.ease != AnimConfig.sDefEase) {
            ease = sc.ease;
        } else {
            ease = config.ease;
        }
        return ease == null ? AnimConfig.sDefEase : ease;
    }

    static long getDelay(AnimConfig config, AnimSpecialConfig sc) {
        return sc != null ? Math.max(0, sc.delay): 0;
    }

    static int getTintMode(AnimConfig config, AnimSpecialConfig sc) {
        return Math.max(config.tintMode, sc != null ? sc.tintMode : AnimConfig.TINT_AUTO);
    }

    static float getFromSpeed(AnimConfig config, AnimSpecialConfig sc) {
        if (sc != null && AnimValueUtils.isValid(sc.fromSpeed)) {
            return sc.fromSpeed;
        }
        return config.fromSpeed;
    }

    public static float chooseSpeed(float speed1, float speed2) {
        if (AnimValueUtils.isInvalid(speed1)) {
            return speed2;
        } else if (AnimValueUtils.isInvalid(speed2)) {
            return speed1;
        } else {
            return Math.max(speed1, speed2);
        }
    }
}

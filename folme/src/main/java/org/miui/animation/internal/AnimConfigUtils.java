package org.miui.animation.internal;

import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.utils.EaseManager;

/* loaded from: classes2.dex */
public class AnimConfigUtils {
    private AnimConfigUtils() {
    }

    public static EaseManager.EaseStyle getEase(AnimConfig animConfig, AnimSpecialConfig animSpecialConfig) {
        EaseManager.EaseStyle easeStyle;
        if (animSpecialConfig == null || (easeStyle = animSpecialConfig.ease) == null || easeStyle == AnimConfig.sDefEase) {
            easeStyle = animConfig.ease;
        }
        return easeStyle == null ? AnimConfig.sDefEase : easeStyle;
    }

    public static long getDelay(AnimConfig animConfig, AnimSpecialConfig animSpecialConfig) {
        if (animSpecialConfig != null) {
            return Math.max(0L, animSpecialConfig.delay);
        }
        return 0L;
    }

    public static int getTintMode(AnimConfig animConfig, AnimSpecialConfig animSpecialConfig) {
        return Math.max(animConfig.tintMode, animSpecialConfig != null ? animSpecialConfig.tintMode : -1);
    }

    public static float getFromSpeed(AnimConfig animConfig, AnimSpecialConfig animSpecialConfig) {
        if (animSpecialConfig != null && AnimValueUtils.isValid(animSpecialConfig.fromSpeed)) {
            return animSpecialConfig.fromSpeed;
        }
        return animConfig.fromSpeed;
    }

    public static float chooseSpeed(float speed1, float speed2) {
        return AnimValueUtils.isInvalid((double) speed1) ? speed2 : AnimValueUtils.isInvalid((double) speed2) ? speed1 : Math.max(speed1, speed2);
    }
}

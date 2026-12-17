/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.styles;

import android.graphics.Color;
import android.os.Build;
import android.view.View;

import org.miui.animation.IAnimTarget;
import org.miui.animation.ViewTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.internal.AnimData;
import org.miui.animation.internal.ThreadPoolUtil;
import org.miui.animation.listener.UpdateInfo;
import org.miui.device.DeviceUtils;

/**
 * @hide
 */
public class ForegroundColorStyle {
    public static final int MIUIX_TOUCH_RECT_LOCATION_MODE_CLEAR = 0x000000;
    public static final int MIUIX_TOUCH_RECT_LOCATION_MODE_DEFAULT = 0x000001;
    public static final int MIUIX_TOUCH_RECT_LOCATION_MODE_ABSOLUTE = 0x000002;
    public static final int MIUIX_TOUCH_RECT_LOCATION_MODE_PADDING = 0x000004;
    public static final int MIUIX_TOUCH_RECT_LOCATION_MODE_RELATIVE = 0x001008;

    public static void start(IAnimTarget target, final int infoTintMode) {
        ThreadPoolUtil.post(new Runnable() {
            @Override
            public void run() {
                View targetView = getView(target);
                if (isInvalid(targetView)) {
                    return;
                }
                int tintMode = infoTintMode;
                TintDrawable drawable = TintDrawable.setAndGet(targetView);
                Object object = targetView.getTag(org.miui.animation.R.id.miuix_animation_tag_view_hover_corners);
                if (object instanceof Float || object instanceof Integer) {
                    float radius = (float) object;
                    drawable.setHoverCorner(radius);
                }
                //Tint分层
                if (DeviceUtils.getDeviceLevel() == DeviceUtils.DEVICE_PRIMARY && tintMode == AnimConfig.TINT_AUTO) {
                    tintMode = AnimConfig.TINT_OPAQUE;
                } else if (tintMode == AnimConfig.TINT_AUTO) {
                    tintMode = AnimConfig.TINT_ALPHA;
                }
                drawable.initTintBuffer(tintMode & AnimConfig.TINT_REGION_USER_DEFINED);
            }
        });
    }

    public static void end(IAnimTarget target, UpdateInfo update) {
        target.post(new Runnable() {
            @Override
            public void run() {
                View targetView = getView(target);
                if (isInvalid(targetView)) {
                    return;
                }
                TintDrawable drawable = TintDrawable.get(targetView);
                int value = (int) update.animInfo.value;
                if (drawable != null && Color.alpha(value) == 0) {
                    drawable.restoreOriginalDrawable();
                }
            }
        });
    }

    public static boolean isValid(IAnimTarget target, AnimData animData) {
        int targetTintColor = (int) animData.targetValue;
        int alpha = targetTintColor >> 24 & 0x000000FF;
        if (alpha == 0) {
            // 当压黑恢复动画遇到view中的tintDrawable因为某些原因被清空时，需要返回false表示不执行这次恢复动画
            View targetView = getView(target);
            if (targetView != null) {
                TintDrawable drawable = TintDrawable.get(targetView);
                if (drawable == null) {
                    Object tag = targetView.getTag(org.miui.animation.R.id.miuix_animation_tag_foreground_color);
                    if (tag != null) {
                        targetView.setTag(org.miui.animation.R.id.miuix_animation_tag_foreground_color, targetTintColor);
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private static View getView(IAnimTarget target) {
        if (target instanceof ViewTarget) {
            return ((ViewTarget) target).getTargetObject();
        }
        return null;
    }

    private static boolean isInvalid(View target) {
        return target == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.M;
    }
}

/**
 * Copyright (C) 2013, Xiaomi Inc. All rights reserved.
 */
package org.miui.animation.font;

import android.annotation.TargetApi;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.TextView;

import java.io.File;

import org.miui.animation.Folme;
import org.miui.animation.utils.CommonUtils;
import org.miui.device.DeviceUtils;

/**
 * @hide
 */
@TargetApi(Build.VERSION_CODES.O)
public class VarFontUtils {

    public static final int MIN_WGHT;

    private static final String KEY_FONT_WEIGHT = "key_miui_font_weight_scale";

    private static final String THEME_FONT_DIR = "/data/system/theme/fonts/";

    private static final String FORMAT_WGHT = "'wght' ";

    private static final int DEFAULT_WGHT = 50;

    private static final int[] MIUI_WGHT;
    private static final int[] MITYPE_WGHT;
    private static final int[][][] RULES;

    private static final boolean IS_USING_VAR_FONT;

    private static boolean isUsingThemeFont() {
        File dir = new File(THEME_FONT_DIR);
        try {
            if (dir.exists()) {
                String[] files = dir.list();
                return files != null && files.length > 0;
            }
        } catch (Exception e) {
            Log.w(CommonUtils.TAG, "isUsingThemeFont, failed to check theme font directory", e);
        }
        return false;
    }

    private static boolean isFontAnimDisabled() {
        try {
            String value = CommonUtils.readProp("ro.miui.ui.font.animation");
            return value.equals("disable");
        } catch (Exception e) {
            Log.w(CommonUtils.TAG, "isFontAnimationEnabled failed", e);
        }
        return false;
    }

    static {
        IS_USING_VAR_FONT = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !isFontAnimDisabled()
                && !isUsingThemeFont()
                && DeviceUtils.getTotalRam() > 6
                && DeviceUtils.getDeviceLevel() > DeviceUtils.DEVICE_PRIMARY;
        Log.w(CommonUtils.TAG, "IS_USING_VAR_FONT " + IS_USING_VAR_FONT);

        if (IS_USING_VAR_FONT) {
            MIUI_WGHT = new int[]{
                    150, 200, 250, 305, 340,
                    400, 480, 540, 630, 700
            };
            MITYPE_WGHT = new int[]{
                    10, 20, 30, 40, 50,
                    60, 70, 80, 90, 100
            };
            MIN_WGHT = 10;

            RULES = new int[3][][];
            // normal rules
            RULES[0] = new int[][]{
                    new int[]{Folme.FontWeight.THIN, Folme.FontWeight.MEDIUM},
                    new int[]{Folme.FontWeight.THIN, Folme.FontWeight.MEDIUM},
                    new int[]{Folme.FontWeight.EXTRA_LIGHT, Folme.FontWeight.DEMI_BOLD},
                    new int[]{Folme.FontWeight.LIGHT, Folme.FontWeight.DEMI_BOLD},
                    new int[]{Folme.FontWeight.LIGHT, Folme.FontWeight.SEMI_BOLD},
                    new int[]{Folme.FontWeight.NORMAL, Folme.FontWeight.BOLD},
                    new int[]{Folme.FontWeight.REGULAR, Folme.FontWeight.BOLD},
                    new int[]{Folme.FontWeight.MEDIUM, Folme.FontWeight.HEAVY},
                    new int[]{Folme.FontWeight.DEMI_BOLD, Folme.FontWeight.HEAVY},
                    new int[]{Folme.FontWeight.SEMI_BOLD, Folme.FontWeight.HEAVY}
            };
            // large rules
            RULES[1] = new int[][]{
                    new int[]{Folme.FontWeight.THIN, Folme.FontWeight.LIGHT},
                    new int[]{Folme.FontWeight.THIN, Folme.FontWeight.NORMAL},
                    new int[]{Folme.FontWeight.EXTRA_LIGHT, Folme.FontWeight.REGULAR},
                    new int[]{Folme.FontWeight.EXTRA_LIGHT, Folme.FontWeight.MEDIUM},
                    new int[]{Folme.FontWeight.LIGHT, Folme.FontWeight.DEMI_BOLD},
                    new int[]{Folme.FontWeight.LIGHT, Folme.FontWeight.SEMI_BOLD},
                    new int[]{Folme.FontWeight.NORMAL, Folme.FontWeight.BOLD},
                    new int[]{Folme.FontWeight.REGULAR, Folme.FontWeight.HEAVY},
                    new int[]{Folme.FontWeight.MEDIUM, Folme.FontWeight.HEAVY},
                    new int[]{Folme.FontWeight.DEMI_BOLD, Folme.FontWeight.HEAVY}
            };
            // small rules
            RULES[2] = new int[][]{
                    new int[]{Folme.FontWeight.THIN, Folme.FontWeight.MEDIUM},
                    new int[]{Folme.FontWeight.EXTRA_LIGHT, Folme.FontWeight.MEDIUM},
                    new int[]{Folme.FontWeight.LIGHT, Folme.FontWeight.MEDIUM},
                    new int[]{Folme.FontWeight.NORMAL, Folme.FontWeight.DEMI_BOLD},
                    new int[]{Folme.FontWeight.NORMAL, Folme.FontWeight.DEMI_BOLD},
                    new int[]{Folme.FontWeight.REGULAR, Folme.FontWeight.SEMI_BOLD},
                    new int[]{Folme.FontWeight.MEDIUM, Folme.FontWeight.BOLD},
                    new int[]{Folme.FontWeight.DEMI_BOLD, Folme.FontWeight.BOLD},
                    new int[]{Folme.FontWeight.SEMI_BOLD, Folme.FontWeight.BOLD},
                    new int[]{Folme.FontWeight.BOLD, Folme.FontWeight.HEAVY}
            };
        } else {
            MIN_WGHT = 0;
            MIUI_WGHT = MITYPE_WGHT = new int[0];
            RULES = new int[0][][];
        }
    }

    private VarFontUtils() {}

    static int getScaleWeight(int fontWeight, float scaleTextSize, int fontType, int scale) {
        if (!IS_USING_VAR_FONT) {
            return fontWeight;
        }
        int[] range = getWeightRange(fontWeight, scaleTextSize);

        int startWght = getWeightByType(range[0], fontType);
        int midWght = getWeightByType(fontWeight, fontType);
        int endWght = getWeightByType(range[1], fontType);

        int wght = midWght;
        if (scale < 50) {
            float t = scale / 50f;
            wght = (int)((1f - t) * startWght + t * midWght);
        } else if (scale > 50) {
            float t = (scale - 50) / 50f;
            wght = (int)((1f - t) * midWght + t * endWght);
        }
        return wght;
    }

    static void setVariationFont(TextView textView, int wght) {
        if (IS_USING_VAR_FONT) {
            textView.setFontVariationSettings(FORMAT_WGHT + wght);
        }
    }

    private static int[] getWeightArray(int fontType) {
        return fontType == Folme.FontType.MITYPE || fontType == Folme.FontType.MITYPE_MONO
                ? MITYPE_WGHT : MIUI_WGHT;
    }

    static int getSysFontScale(Context context) {
        ContentResolver resolver = context.getContentResolver();
        return Settings.System.getInt(resolver, KEY_FONT_WEIGHT, DEFAULT_WGHT);
    }

    private static int[] getWeightRange(int fontWeight, float textSize) {
        int idx = 0;
        if (textSize > 20f) {
            idx = 1;
        } else if (textSize > 0f && textSize < 12f) {
            idx = 2;
        }
        return RULES[idx][fontWeight];
    }

    private static int getWeightByType(int fontWeight, int fontType) {
        return getWeightArray(fontType)[fontWeight];
    }
}

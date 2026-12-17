/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation;

import org.miui.animation.base.AnimConfig;

import android.widget.TextView;

public interface IVarFontStyle extends IStateContainer {

    IVarFontStyle useAt(TextView textView, int initFontType, int fromFontWeight);
    IVarFontStyle to(int toFontWeight, AnimConfig... config);
    IVarFontStyle setTo(int toFontWeight);
    IVarFontStyle fromTo(int fromFontWeight, int toFontWeight, AnimConfig... config);
}

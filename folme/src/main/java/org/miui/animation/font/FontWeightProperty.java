/**
 * Copyright (C) 2013, Xiaomi Inc. All rights reserved.
 */
package org.miui.animation.font;

import android.annotation.TargetApi;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Objects;

import org.miui.animation.property.ISpecificProperty;
import org.miui.animation.property.ViewProperty;

@TargetApi(Build.VERSION_CODES.O)
public class FontWeightProperty extends ViewProperty implements ISpecificProperty {

    private static final String NAME = "fontweight";

    private WeakReference<TextView> mTextViewRef;
    private int mFontType;
    private float mCurWeight = Float.MAX_VALUE;

    public FontWeightProperty(TextView view, int fontType) {
        super(NAME);
        mTextViewRef = new WeakReference<>(view);
        mFontType = fontType;
    }

    public TextView getTextView() {
        return mTextViewRef.get();
    }

    public float getScaledTextSize() {
        TextView textView = mTextViewRef.get();
        if (textView != null) {
            return textView.getTextSize() / textView.getResources()
                    .getDisplayMetrics().scaledDensity;
        }
        return 0;
    }

    @Override
    public float getValue(View object) {
        return mCurWeight;
    }

    @Override
    public void setValue(View object, float value) {
        mCurWeight = value;
        TextView textView = mTextViewRef.get();
        if (textView != null) {
            VarFontUtils.setVariationFont(textView, (int) value);
        }
    }

    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        if (!super.equals(object)) return false;
        FontWeightProperty that = (FontWeightProperty) object;
        TextView textView = mTextViewRef.get();
        TextView textView1 = that.mTextViewRef.get();
        return textView != null && textView.equals(textView1);
    }

    public int hashCode() {
        TextView textView = mTextViewRef.get();
        if (textView != null) {
            return Objects.hash(super.hashCode(), textView);
        }
        return Objects.hash(super.hashCode(), mTextViewRef);
    }

    @Override
    public float getSpecificValue(float value) {
        TextView textView = mTextViewRef.get();
        if (value < VarFontUtils.MIN_WGHT && textView != null) {
            int sysScale = VarFontUtils.getSysFontScale(textView.getContext());
            return VarFontUtils.getScaleWeight((int) value, getScaledTextSize(),
                    mFontType, sysScale);
        }
        return value;
    }
}

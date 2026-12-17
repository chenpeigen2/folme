package org.miui.animation.controller;

import android.widget.TextView;

import org.miui.animation.Folme;
import org.miui.animation.IVarFontStyle;
import org.miui.animation.ViewTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.font.FontWeightProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.EaseManager;

public class FolmeFont extends FolmeBase implements IVarFontStyle {

    private static final String ALIAS_FONT_INIT = "fontInit";
    private static final String ALIAS_FONT_TARGET = "fontTarget";
    public enum FontType {
        INIT, TARGET
    }

    private FontWeightProperty mProperty;
    private int mInitValue;
    private AnimConfig mDefaultTo = new AnimConfig();
    private boolean mIsInitSet;

    public FolmeFont() {
        super();
        mDefaultTo.setEase(EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING, 350, 0.9f, 0.86f));
    }

    @Override
    public IVarFontStyle useAt(TextView textView, int initFontType, int fromFontWeight) {
        mState = new FolmeState(Folme.getTarget(textView, ViewTarget.sCreator));
        mState.addState(new AnimState(FontType.INIT, ALIAS_FONT_INIT));
        mState.addState(new AnimState(FontType.TARGET, ALIAS_FONT_TARGET));
        mProperty = new FontWeightProperty(textView, initFontType);
        mInitValue = fromFontWeight;
        mState.getState(FontType.INIT).add(mProperty, fromFontWeight);
        mIsInitSet = false;
        return this;
    }

    @Override
    public void clean() {
        super.clean();
        mState = null;
        mProperty = null;
        mInitValue = 0;
    }

    @Override
    public IVarFontStyle to(int toFontWeight, AnimConfig... config) {
        if (mState != null) {
            if (!mIsInitSet) {
                mIsInitSet = true;
                mState.setTo(FontType.INIT);
            }
            AnimConfig[] configArray = CommonUtils.mergeArray(config, mDefaultTo);
            if (mInitValue == toFontWeight) {
                mState.to(FontType.INIT, configArray);
            } else {
                mState.getState(FontType.TARGET).add(mProperty, toFontWeight);
                mState.to(FontType.TARGET, configArray);
            }
        }
        return this;
    }

    @Override
    public IVarFontStyle setTo(int toFontWeight) {
        if (mState != null) {
            mState.getState(FontType.TARGET).add(mProperty, toFontWeight);
            mState.setTo(FontType.TARGET);
        }
        return this;
    }

    @Override
    public IVarFontStyle fromTo(int fromFontWeight, int toFontWeight, AnimConfig... config) {
        if (mState != null) {
            mState.getState(FontType.INIT).add(mProperty, fromFontWeight);
            mState.getState(FontType.TARGET).add(mProperty, toFontWeight);
            mState.fromTo(FontType.INIT, FontType.TARGET, config);
        }
        return this;
    }
}

package org.miui.animation.styles;

import org.miui.animation.Folme;
import org.miui.animation.FolmeEase;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.utils.EaseManager;
import org.miui.device.DeviceUtils;

/* loaded from: classes2.dex */
public class AlphaBlendingStateEffect extends DrawableStateEffect {
    private static final AnimConfig ACTIVATE_ENTER_CONFIG;
    private static final AnimConfig ACTIVATE_EXIT_CONFIG;
    private static final String ALPHA_F = "alphaF";
    private static final AnimConfig DISABLE_ENTER_CONFIG;
    private static final AnimConfig DISABLE_EXIT_CONFIG;
    private static final AnimConfig HOVER_ENTER_CONFIG;
    private static final AnimConfig HOVER_EXIT_CONFIG;
    private static final AnimConfig NORMAL_ENTER_CONFIG;
    private static final AnimConfig NORMAL_EXIT_CONFIG;
    private static final AnimConfig PRESS_ENTER_CONFIG;
    private static final AnimConfig PRESS_EXIT_CONFIG;
    public float activatedAlpha;
    public float checkedAlpha;
    public float disabledAlpha;
    public float focusedAlpha;
    public float hoveredAlpha;
    public float hoveredCheckedAlpha;
    private float mAlpha;
    private final AlphaObserver mAlphaObserver;
    public float normalAlpha;
    public float pressedAlpha;

    public interface AlphaObserver {
        void onAlphaChanged(float alpha);
    }

    static {
        if (!DeviceUtils.isMiuiLiteV2() && !DeviceUtils.isLiteV1StockPlus() && !DeviceUtils.isMiuiMiddle()) {
            NORMAL_ENTER_CONFIG = new AnimConfig().setEase(FolmeEase.spring(1.0f, 0.35f));
            NORMAL_EXIT_CONFIG = new AnimConfig().setEase(FolmeEase.sineOut(350L));
            DISABLE_ENTER_CONFIG = new AnimConfig().setEase(FolmeEase.spring(1.0f, 0.35f));
            DISABLE_EXIT_CONFIG = new AnimConfig().setEase(FolmeEase.sineOut(350L));
            HOVER_ENTER_CONFIG = new AnimConfig().setEase(EaseManager.getStyle(-2, 1.0f, 0.6f));
            HOVER_EXIT_CONFIG = new AnimConfig().setEase(EaseManager.getStyle(-2, 0.96f, 0.2f));
            AnimConfig ease = new AnimConfig().setEase(EaseManager.getStyle(-2, 1.0f, 0.2f));
            PRESS_ENTER_CONFIG = ease;
            AnimConfig ease2 = new AnimConfig().setEase(EaseManager.getStyle(-2, 0.95f, 0.35f));
            PRESS_EXIT_CONFIG = ease2;
            ACTIVATE_ENTER_CONFIG = ease;
            ACTIVATE_EXIT_CONFIG = ease2;
        } else {
            NORMAL_ENTER_CONFIG = null;
            NORMAL_EXIT_CONFIG = null;
            DISABLE_ENTER_CONFIG = null;
            DISABLE_EXIT_CONFIG = null;
            HOVER_ENTER_CONFIG = null;
            HOVER_EXIT_CONFIG = null;
            PRESS_ENTER_CONFIG = null;
            PRESS_EXIT_CONFIG = null;
            ACTIVATE_ENTER_CONFIG = null;
            ACTIVATE_EXIT_CONFIG = null;
        }
    }

    public AlphaBlendingStateEffect(AlphaObserver alphaObserver) {
        this.mAlphaObserver = alphaObserver;
    }

    public void setAlphaF(float alphaF) {
        this.mAlpha = alphaF;
        this.mAlphaObserver.onAlphaChanged(alphaF);
    }

    public float getAlphaF() {
        return this.mAlpha;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void initStates() {
        if (this.mEnableAnim) {
            this.mNormalState = new AnimState().add("alphaF", this.normalAlpha);
            this.mPressedState = new AnimState().add("alphaF", this.pressedAlpha);
            this.mHoveredState = new AnimState().add("alphaF", this.hoveredAlpha);
            this.mFocusedState = new AnimState().add("alphaF", this.focusedAlpha);
            this.mActivatedState = new AnimState().add("alphaF", this.activatedAlpha);
            this.mActivatedPressedState = new AnimState().add("alphaF", this.pressedAlpha + this.activatedAlpha);
            this.mHoveredActivatedState = new AnimState().add("alphaF", this.hoveredAlpha + this.activatedAlpha);
            this.mHoveredPressedState = new AnimState().add("alphaF", this.hoveredAlpha + this.pressedAlpha);
            this.mCheckedState = new AnimState().add("alphaF", this.checkedAlpha);
            this.mHoveredCheckedState = new AnimState().add("alphaF", this.hoveredCheckedAlpha);
            this.mDisabledState = new AnimState().add("alphaF", this.disabledAlpha);
            return;
        }
        setToNormal();
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void jumpToCurrentState() {
        if (isAnimEnabled()) {
            Folme.ObjectFolmeImpl objectFolmeImpl = this.mFolmeAnimator;
            objectFolmeImpl.setTo(objectFolmeImpl.state().getCurrentState());
        } else {
            setAlphaF(this.mAlpha);
        }
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getHoverEnterConfig() {
        return HOVER_ENTER_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getHoverExitConfig() {
        return HOVER_EXIT_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getPressEnterConfig() {
        return PRESS_ENTER_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getPressExitConfig() {
        return PRESS_EXIT_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getActivateEnterConfig() {
        return ACTIVATE_ENTER_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getActivateExitConfig() {
        return ACTIVATE_EXIT_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getNormalEnterConfig() {
        return NORMAL_ENTER_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getNormalExitConfig() {
        return NORMAL_EXIT_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getDisableEnterConfig() {
        return DISABLE_ENTER_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public AnimConfig getDisableExitConfig() {
        return DISABLE_EXIT_CONFIG;
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToNormal() {
        setAlphaF(this.normalAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToPressed() {
        setAlphaF(this.pressedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToActivated() {
        setAlphaF(this.activatedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToActivatedPressed() {
        setAlphaF(this.activatedAlpha + this.pressedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToHovered() {
        setAlphaF(this.hoveredAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToHoveredActivated() {
        setAlphaF(this.hoveredAlpha + this.activatedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToHoveredPressed() {
        setAlphaF(this.hoveredAlpha + this.pressedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToHoveredChecked() {
        setAlphaF(this.hoveredAlpha + this.checkedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToFocused() {
        setAlphaF(this.focusedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToFocusedPressed() {
        setAlphaF(this.focusedAlpha + this.pressedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToChecked() {
        setAlphaF(this.checkedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToCheckedPressed() {
        setAlphaF(this.checkedAlpha + this.pressedAlpha);
    }

    @Override // org.miui.animation.styles.DrawableStateEffect
    public void setToDisable() {
        setAlphaF(this.disabledAlpha);
    }
}

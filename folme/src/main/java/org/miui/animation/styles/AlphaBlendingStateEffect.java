package org.miui.animation.styles;

import org.miui.animation.Folme;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.utils.EaseManager;
import org.miui.device.DeviceUtils;

public class AlphaBlendingStateEffect extends DrawableStateEffect{

    private static final String ALPHA_F = "alphaF";
    private static final AnimConfig HOVER_ENTER_CONFIG;
    private static final AnimConfig HOVER_EXIT_CONFIG;
    private static final AnimConfig PRESS_ENTER_CONFIG;
    private static final AnimConfig PRESS_EXIT_CONFIG;
    private static final AnimConfig ACTIVATE_ENTER_CONFIG;
    private static final AnimConfig ACTIVATE_EXIT_CONFIG;
    private float mAlpha;
    public float normalAlpha;
    public float pressedAlpha;
    public float hoveredAlpha;
    public float activatedAlpha;
    public float checkedAlpha;
    public float hoveredCheckedAlpha;
    public float focusedAlpha;
    private final AlphaObserver mAlphaObserver;

    static {
        boolean isLiteAnimation =
                DeviceUtils.isMiuiLiteV2()
                        || DeviceUtils.isLiteV1StockPlus()
                        || DeviceUtils.isMiuiMiddle();
        if (!isLiteAnimation) {
            HOVER_ENTER_CONFIG = new AnimConfig().setEase(EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_PHY, 1.0f, 0.6f));
            HOVER_EXIT_CONFIG = new AnimConfig().setEase(EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_PHY, 0.96f, 0.2f));
            PRESS_ENTER_CONFIG = new AnimConfig().setEase(EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_PHY, 1.0f, 0.2f));
            PRESS_EXIT_CONFIG = new AnimConfig().setEase(EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_PHY, 0.95f, 0.35f));
            ACTIVATE_ENTER_CONFIG = PRESS_ENTER_CONFIG;
            ACTIVATE_EXIT_CONFIG = PRESS_EXIT_CONFIG;
        } else {
            HOVER_ENTER_CONFIG = null;
            HOVER_EXIT_CONFIG = null;
            PRESS_ENTER_CONFIG = null;
            PRESS_EXIT_CONFIG = null;
            ACTIVATE_ENTER_CONFIG = null;
            ACTIVATE_EXIT_CONFIG = null;
        }
    }

    public AlphaBlendingStateEffect(AlphaObserver observer) {
        mAlphaObserver = observer;
    }

    public void setAlphaF(float alphaF) {
        this.mAlpha = alphaF;
        mAlphaObserver.onAlphaChanged(this.mAlpha);
    }

    public float getAlphaF() {
        return this.mAlpha;
    }

    @Override
    public void initStates() {
        if (mEnableAnim) {
            mNormalState = new AnimState().add(ALPHA_F, normalAlpha);
            mPressedState = new AnimState().add(ALPHA_F, pressedAlpha);
            mHoveredState = new AnimState().add(ALPHA_F, hoveredAlpha);
            mFocusedState = new AnimState().add(ALPHA_F, focusedAlpha);
            mActivatedState = new AnimState().add(ALPHA_F, activatedAlpha);
            mActivatedPressedState = new AnimState().add(ALPHA_F, pressedAlpha + activatedAlpha);
            mHoveredActivatedState = new AnimState().add(ALPHA_F, hoveredAlpha + activatedAlpha);
            mHoveredPressedState = new AnimState().add(ALPHA_F, hoveredAlpha + pressedAlpha);
            mCheckedState = new AnimState().add(ALPHA_F, checkedAlpha);
            mHoveredCheckedState = new AnimState().add(ALPHA_F, hoveredCheckedAlpha);
            mFolmeState = Folme.useValue(this);
            mFolmeState.setTo(mNormalState);
        } else {
            setToNormal();
        }
    }

    @Override
    public void jumpToCurrentState() {
        if (mEnableAnim) {
            mFolmeState.setTo(mFolmeState.getCurrentState());
        } else {
            setAlphaF(mAlpha);
        }
    }

    @Override
    protected AnimConfig getHoverEnterConfig() {
        return HOVER_ENTER_CONFIG;
    }

    @Override
    protected AnimConfig getHoverExitConfig() {
        return HOVER_EXIT_CONFIG;
    }

    @Override
    protected AnimConfig getPressEnterConfig() {
        return PRESS_ENTER_CONFIG;
    }

    @Override
    protected AnimConfig getPressExitConfig() {
        return PRESS_EXIT_CONFIG;
    }

    @Override
    protected AnimConfig getActivateEnterConfig() {
        return ACTIVATE_ENTER_CONFIG;
    }

    @Override
    protected AnimConfig getActivateExitConfig() {
        return ACTIVATE_EXIT_CONFIG;
    }

    @Override
    protected void setToNormal() {
        setAlphaF(normalAlpha);
    }

    @Override
    protected void setToPressed() {
        setAlphaF(pressedAlpha);
    }

    @Override
    protected void setToActivated() {
        setAlphaF(activatedAlpha);
    }

    @Override
    protected void setToActivatedPressed() {
        setAlphaF(activatedAlpha + pressedAlpha);
    }

    @Override
    protected void setToHovered() {
        setAlphaF(hoveredAlpha);
    }

    @Override
    protected void setToHoveredActivated() {
        setAlphaF(hoveredAlpha + activatedAlpha);
    }

    @Override
    protected void setToHoveredPressed() {
        setAlphaF(hoveredAlpha + pressedAlpha);
    }

    @Override
    protected void setToHoveredChecked() {
        setAlphaF(hoveredAlpha + checkedAlpha);
    }

    @Override
    protected void setToFocused() {
        setAlphaF(focusedAlpha);
    }

    @Override
    protected void setToFocusedPressed() {
        setAlphaF(focusedAlpha + pressedAlpha);
    }

    @Override
    protected void setToChecked() {
        setAlphaF(checkedAlpha);
    }

    @Override
    protected void setToCheckedPressed() {
        setAlphaF(checkedAlpha + pressedAlpha);
    }

    public interface AlphaObserver {
        void onAlphaChanged(float alpha);
    }
}

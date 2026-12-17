package org.miui.animation.styles;

import android.util.StateSet;

import androidx.annotation.NonNull;

import org.miui.animation.IStateStyle;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.controller.AnimState;

public abstract class DrawableStateEffect {
    public static final int[] STATE_PRESSED = new int[]{android.R.attr.state_pressed};
    public static final int[] STATE_DRAG_HOVERED = new int[]{android.R.attr.state_drag_hovered};
    public static final int[] STATE_SELECTED = new int[]{android.R.attr.state_selected};
    public static final int[] STATE_SELECTED_PRESSED = new int[]{android.R.attr.state_selected, android.R.attr.state_pressed};
    public static final int[] STATE_HOVERED_ACTIVATED = new int[]{android.R.attr.state_hovered,
            android.R.attr.state_activated};
    public static final int[] STATE_HOVERED_SELECTED = new int[]{android.R.attr.state_hovered,
            android.R.attr.state_selected};
    public static final int[] STATE_HOVERED_PRESSED = new int[]{android.R.attr.state_hovered,
            android.R.attr.state_pressed};
    public static final int[] STATE_HOVERED = new int[]{android.R.attr.state_hovered};
    public static final int[] STATE_ACTIVATED = new int[]{android.R.attr.state_activated};
    public static final int[] STATE_ACTIVATED_PRESSED = new int[]{android.R.attr.state_activated, android.R.attr.state_pressed};
    public static final int[] STATE_CHECKED = new int[]{android.R.attr.state_checked};
    public static final int[] STATE_HOVERED_CHECKED = new int[]{android.R.attr.state_hovered,
            android.R.attr.state_checked};
    public static final int[] STATE_FOCUSED = new int[]{android.R.attr.state_focused};
    protected boolean mEnableAnim;
    protected AnimState mNormalState;
    protected AnimState mHoveredState;
    protected AnimState mPressedState;
    protected AnimState mActivatedPressedState;
    protected AnimState mFocusedState;
    protected AnimState mActivatedState;
    protected AnimState mHoveredActivatedState;
    protected AnimState mHoveredPressedState;
    protected AnimState mCheckedState;
    protected AnimState mHoveredCheckedState;
    protected IStateStyle mFolmeState;
    
    private boolean mPressed;
    private boolean mHovered;
    private boolean mFocused;
    private boolean mActivated;
    private boolean mChecked;

    public abstract void initStates();

    public abstract void jumpToCurrentState();

    public void setEnableAnim(boolean enableAnim) {
        mEnableAnim = enableAnim;
    }

    protected abstract AnimConfig getHoverEnterConfig();
    protected abstract AnimConfig getHoverExitConfig();
    protected abstract AnimConfig getPressEnterConfig();
    protected abstract AnimConfig getPressExitConfig();
    protected abstract AnimConfig getActivateEnterConfig();
    protected abstract AnimConfig getActivateExitConfig();

    public boolean onStateChange(@NonNull int[] state) {
        if (StateSet.stateSetMatches(STATE_ACTIVATED_PRESSED, state)
                || StateSet.stateSetMatches(STATE_SELECTED_PRESSED, state)) {
            return toActivatedPressedState();
        }
        if (StateSet.stateSetMatches(STATE_PRESSED, state)
                || StateSet.stateSetMatches(STATE_DRAG_HOVERED, state)
                || StateSet.stateSetMatches(STATE_SELECTED, state)) {
            return toPressedState();
        }
        if (StateSet.stateSetMatches(STATE_FOCUSED, state)) {
            return toFocusedState();
        }
        if (StateSet.stateSetMatches(STATE_HOVERED_ACTIVATED, state)
                || StateSet.stateSetMatches(STATE_HOVERED_SELECTED, state)) {
            return toHoveredActivatedState();
        }
        if (StateSet.stateSetMatches(STATE_HOVERED_PRESSED, state)) {
            return toHoveredPressedState();
        }
        if (StateSet.stateSetMatches(STATE_HOVERED_CHECKED, state)) {
            return toHoveredCheckedState();
        }
        if (StateSet.stateSetMatches(STATE_HOVERED, state)) {
            return toHoveredState();
        }
        if (StateSet.stateSetMatches(STATE_ACTIVATED, state)) {
            return toActivatedState();
        }
        if (StateSet.stateSetMatches(STATE_CHECKED, state)) {
            return toCheckedState();
        }
        return toNormalState();
    }

    protected abstract void setToNormal();
    protected abstract void setToPressed();
    protected abstract void setToActivated();
    protected abstract void setToActivatedPressed();
    protected abstract void setToHovered();
    protected abstract void setToHoveredActivated();
    protected abstract void setToHoveredPressed();
    protected abstract void setToHoveredChecked();
    protected abstract void setToFocused();
    protected abstract void setToFocusedPressed();
    protected abstract void setToChecked();
    protected abstract void setToCheckedPressed();

    private boolean toPressedState() {
        if (mPressed) {
            // still pressed
            return false;
        }
        // enter pressed
        if (mEnableAnim) {
            mFolmeState.to(mPressedState, getPressEnterConfig());
        } else {
            setToPressed();
        }
        mPressed = true;
        mHovered = false;
        mActivated = false;
        mFocused = false;
        return true;
    }

    private boolean toActivatedPressedState() {
        if (mPressed && mActivated) {
            // still pressed and activated
            return false;
        }
        if (mPressed) {
            mActivated = true;
            if (mEnableAnim) {
                mFolmeState.to(mActivatedPressedState, getActivateEnterConfig());
            } else {
                setToActivatedPressed();
            }
            return true;
        }
        if (mActivated) {
            mPressed = true;
            if (mEnableAnim) {
                mFolmeState.to(mActivatedPressedState, getActivateEnterConfig());
            } else {
                setToActivatedPressed();
            }
            return true;
        }
        mPressed = true;
        mActivated = true;
        mHovered = false;
        mFocused = false;
        if (mEnableAnim) {
            mFolmeState.to(mActivatedPressedState, getPressEnterConfig());
        } else {
            setToActivatedPressed();
        }
        return true;
    }

    private boolean toHoveredActivatedState() {
        if (mPressed) {
            // exit pressed
            mPressed = false;
            mHovered = true;
            mActivated = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredActivatedState, getPressExitConfig());
            } else {
                setToHoveredActivated();
            }
            return true;
        }
        if (mHovered && mActivated) {
            // still hovered & activated
            return false;
        }
        if (mHovered) {
            // enter activated
            mActivated = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredActivatedState, getActivateEnterConfig());
            } else {
                setToHoveredActivated();
            }
            return true;
        }
        if (mActivated) {
            // enter hovered
            mHovered = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredActivatedState, getHoverEnterConfig());
            } else {
                setToHoveredActivated();
            }
            return true;
        }
        // enter hover & activated
        mActivated = true;
        mHovered = true;
        if (mEnableAnim) {
            mFolmeState.to(mHoveredActivatedState, getHoverEnterConfig());
        } else {
            setToHoveredActivated();
        }
        return true;
    }

    private boolean toHoveredPressedState() {
        if (mHovered && mPressed) {
            // still hovered & activated
            return false;
        }
        if (mActivated) {
            mActivated = false;
            mHovered = true;
            mPressed = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredPressedState, getHoverEnterConfig());
            } else {
                setToHoveredPressed();
            }
            return true;
        }
        if (mPressed) {
            mHovered = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredPressedState, getHoverEnterConfig());
            } else {
                setToHoveredPressed();
            }
            return true;
        }
        if (mHovered) {
            mPressed = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredPressedState, getPressEnterConfig());
            } else {
                setToHoveredPressed();
            }
            return true;
        }
        mPressed = true;
        mHovered = true;
        if (mEnableAnim) {
            mFolmeState.to(mHoveredPressedState, getHoverEnterConfig());
        } else {
            setToHoveredPressed();
        }
        return true;
    }

    private boolean toHoveredCheckedState() {
        if (mPressed) {
            // exit pressed
            mPressed = false;
            mHovered = true;
            mChecked = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredCheckedState, getPressExitConfig());
            } else {
                setToHoveredChecked();
            }
            return true;
        }
        if (mHovered && mChecked) {
            // still hovered & checked
            return false;
        }
        if (mHovered) {
            // enter activated
            mChecked = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredCheckedState, getActivateEnterConfig());
            } else {
                setToHoveredChecked();
            }
            return true;
        }
        if (mChecked) {
            // enter hovered
            mHovered = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredCheckedState, getHoverEnterConfig());
            } else {
                setToHoveredChecked();
            }
            return true;
        }
        // enter hover & checked
        mChecked = true;
        mHovered = true;
        if (mEnableAnim) {
            mFolmeState.to(mHoveredCheckedState, getHoverEnterConfig());
        } else {
            setToHoveredChecked();
        }
        return true;
    }

    private boolean toHoveredState() {
        if (mPressed) {
            // exit pressed
            mPressed = false;
            mActivated = false;
            mChecked = false;
            mFocused = false;
            mHovered = true;
            if (mEnableAnim) {
                mFolmeState.to(mHoveredState, getPressExitConfig());
            } else {
                setToHovered();
            }
            return true;
        }
        if (mHovered) {
            // still hovered
            return false;
        }
        // enter hovered
        mHovered = true;
        mActivated = false;
        mChecked = false;
        if (mEnableAnim) {
            mFolmeState.to(mHoveredState, getHoverEnterConfig());
        } else {
            setToHovered();
        }
        return true;
    }

    private boolean toFocusedState() {
        if (mPressed) {
            // exit pressed
            mPressed = false;
            mHovered = false;
            mActivated = false;
            mChecked = false;
            mFocused = true;
            if (mEnableAnim) {
                mFolmeState.to(mFocusedState, getPressExitConfig());
            } else {
                setToFocused();
            }
            return true;
        }
        if (mFocused) {
            // still focused
            return false;
        }
        // enter focused
        mFocused = true;
        mActivated = false;
        mChecked = false;
        if (mEnableAnim) {
            mFolmeState.to(mFocusedState, getHoverEnterConfig());
        } else {
            setToFocused();
        }
        return true;
    }

    private boolean toActivatedState() {
        if (mPressed) {
            // exit pressed
            mPressed = false;
            mHovered = false;
            mActivated = true;
            if (mEnableAnim) {
                mFolmeState.to(mActivatedState, getPressExitConfig());
            } else {
                setToActivated();
            }
            return true;
        }
        if (mHovered) {
            // exit hovered (maybe with activated)
            mHovered = false;
            mActivated = true;
            if (mEnableAnim) {
                mFolmeState.to(mActivatedState, getHoverExitConfig());
            } else {
                setToActivated();
            }
            return true;
        }
        if (mActivated) {
            // still activated
            return false;
        }
        // enter activated
        mActivated = true;
        if (mEnableAnim) {
            mFolmeState.to(mActivatedState, getActivateEnterConfig());
        } else {
            setToActivated();
        }
        return true;
    }

    private boolean toCheckedState() {
        if (mPressed) {
            // exit pressed
            mPressed = false;
            mHovered = false;
            mChecked = true;
            if (mEnableAnim) {
                mFolmeState.to(mCheckedState, getPressExitConfig());
            } else {
                setToChecked();
            }
            return true;
        }
        if (mHovered) {
            // exit hovered (maybe with checked)
            mHovered = false;
            mChecked = true;
            if (mEnableAnim) {
                mFolmeState.to(mCheckedState, getHoverExitConfig());
            } else {
                setToChecked();
            }
            return true;
        }
        if (mChecked) {
            // still checked
            return false;
        }
        // enter checked
        mChecked = true;
        if (mEnableAnim) {
            mFolmeState.to(mCheckedState, getActivateEnterConfig());
        } else {
            setToChecked();
        }
        return true;
    }

    private boolean toNormalState() {
        if (mPressed) {
            // exit pressed
            mPressed = false;
            mHovered = false;
            mFocused = false;
            mActivated = false;
            mChecked = false;
            if (mEnableAnim) {
                mFolmeState.to(mNormalState, getPressExitConfig());
            } else {
                setToNormal();
            }
            return true;
        }
        if (mHovered) {
            // exit hovered (maybe with activated)
            mHovered = false;
            mActivated = false;
            mChecked = false;
            if (mEnableAnim) {
                mFolmeState.to(mNormalState, getHoverExitConfig());
            } else {
                setToNormal();
            }
            return true;
        }
        if (mFocused) {
            // exit hovered (maybe with activated)
            mFocused = false;
            mActivated = false;
            mChecked = false;
            if (mEnableAnim) {
                mFolmeState.to(mNormalState, getHoverExitConfig());
            } else {
                setToNormal();
            }
            return true;
        }
        if (mActivated) {
            // exit activated
            mActivated = false;
            if (mEnableAnim) {
                mFolmeState.to(mNormalState, getActivateExitConfig());
            } else {
                setToNormal();
            }
            return true;
        }
        if (mChecked) {
            // exit checked
            mChecked = false;
            if (mEnableAnim) {
                mFolmeState.to(mNormalState, getActivateExitConfig());
            } else {
                setToNormal();
            }
            return true;
        }
        return false;
    }
}

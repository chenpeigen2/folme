package org.miui.animation.physics;

import java.util.LinkedList;
import java.util.List;

public class SpringAnimationSet {

    private List<SpringAnimation> mAnimationContainer;

    public SpringAnimationSet() {
        mAnimationContainer = new LinkedList<>();
    }

    public void start() {
        if (!mAnimationContainer.isEmpty()) {
            for (SpringAnimation springAnimation : mAnimationContainer) {
                if (springAnimation != null) {
                    springAnimation.start();
                }
            }
        }
    }

    public void cancel() {
        if (!mAnimationContainer.isEmpty()) {
            for (SpringAnimation springAnimation : mAnimationContainer) {
                if (springAnimation != null) {
                    springAnimation.cancel();
                }
            }
            mAnimationContainer.clear();
        }
    }

    public void endAnimation() {
        if (!mAnimationContainer.isEmpty()) {
            for (SpringAnimation springAnimation : mAnimationContainer) {
                if (springAnimation != null) {
                    springAnimation.skipToEnd();
                }
            }
            mAnimationContainer.clear();
        }
    }

    public void play(SpringAnimation springAnimation) {
        if (springAnimation != null) {
            mAnimationContainer.add(springAnimation);
        }
    }

    public void playTogether(SpringAnimation... animations) {
        for (SpringAnimation springAnimation : animations) {
            if (springAnimation != null) {
                mAnimationContainer.add(springAnimation);
            }
        }
    }
}

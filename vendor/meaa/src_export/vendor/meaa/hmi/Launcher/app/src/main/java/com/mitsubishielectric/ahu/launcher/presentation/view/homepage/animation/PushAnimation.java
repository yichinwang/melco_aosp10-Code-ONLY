/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.animation;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 26.05.20
 */
final class PushAnimation {

    private static final int ANIMATION_DURATION = 400;

    private final AnimationUtils mAnimationUtils;

    PushAnimation() {
        mAnimationUtils = new AnimationUtils();
    }

    /**
     * Animation works for views inside ConstraintLayout only
     */
    void start(@NonNull final View dragView, @NonNull final View dropView) {
        if (mAnimationUtils.areViewsInConstraint(dragView, dropView)) {
            ConstraintLayout parentLayout = (ConstraintLayout) dragView.getParent();
            mAnimationUtils.swapViews(parentLayout, dragView, dropView);

            parentLayout.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(final View v,
                                           final int left, final int top, final int right, final int bottom,
                                           final int oldLeft, final int oldTop, final int oldRight, final int oldBottom) {
                    parentLayout.removeOnLayoutChangeListener(this);

                    final int leftX = (int) dragView.getX();
                    final int leftY = (int) dragView.getY();
                    final int rightX = (int) dropView.getX();
                    final int rightY = (int) dropView.getY();

                    dropView.setTranslationX(leftX - rightX);
                    dropView.setTranslationY(leftY - rightY);
                    dropView
                            .animate()
                            .translationX(0)
                            .translationY(0)
                            .setInterpolator(new AccelerateDecelerateInterpolator())
                            .setDuration(ANIMATION_DURATION);
                }
            });
        }
    }
}

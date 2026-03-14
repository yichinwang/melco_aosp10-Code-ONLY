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
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 21.05.20
 */
final class SwapAnimation {

    private static final int ANIMATION_DURATION = 400;

    private final AnimationUtils mAnimationUtils;

    SwapAnimation() {
        mAnimationUtils = new AnimationUtils();
    }

    /**
     * Animation works for views inside ConstraintLayout only
     */
    void start(@NonNull final View leftView, @NonNull final View rightView) {
        if (mAnimationUtils.areViewsInConstraint(leftView, rightView)) {
            ConstraintLayout parentLayout = (ConstraintLayout) leftView.getParent();
            mAnimationUtils.swapViews(parentLayout, leftView, rightView);

            parentLayout.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(final View v,
                                           final int left, final int top, final int right, final int bottom,
                                           final int oldLeft, final int oldTop, final int oldRight, final int oldBottom) {
                    parentLayout.removeOnLayoutChangeListener(this);

                    final int leftX = (int) leftView.getX();
                    final int leftY = (int) leftView.getY();
                    final int rightX = (int) rightView.getX();
                    final int rightY = (int) rightView.getY();

                    leftView.setTranslationX(rightX - leftX);
                    leftView.setTranslationY(rightY - leftY);
                    leftView
                            .animate()
                            .translationX(0)
                            .translationY(0)
                            .setInterpolator(new AccelerateDecelerateInterpolator())
                            .setDuration(ANIMATION_DURATION);

                    rightView.setTranslationX(leftX - rightX);
                    rightView.setTranslationY(leftY - rightY);
                    rightView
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

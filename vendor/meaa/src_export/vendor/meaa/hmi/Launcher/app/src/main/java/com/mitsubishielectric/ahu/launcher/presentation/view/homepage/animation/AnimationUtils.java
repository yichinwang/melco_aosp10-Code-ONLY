/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.animation;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import android.view.View;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 27.05.20
 */
final class AnimationUtils {

    final boolean areViewsInConstraint(@NonNull final  View leftView, @NonNull final  View rightView) {
        return leftView.getParent() instanceof ConstraintLayout &&
                rightView.getParent() instanceof ConstraintLayout;
    }

    final synchronized void swapViews(@NonNull final  ConstraintLayout parentLayout,
                                      @NonNull final  View leftView,
                                      @NonNull final  View rightView) {
        final int leftIndex = parentLayout.indexOfChild(leftView);
        final int rightIndex = parentLayout.indexOfChild(rightView);

        final ConstraintLayout.LayoutParams leftParams = (ConstraintLayout.LayoutParams) leftView.getLayoutParams();
        final ConstraintLayout.LayoutParams rightParams = (ConstraintLayout.LayoutParams) rightView.getLayoutParams();

        parentLayout.removeView(leftView);
        parentLayout.removeView(rightView);

        if (leftIndex < rightIndex) {
            parentLayout.addView(rightView, leftIndex, leftParams);
            parentLayout.addView(leftView, rightIndex, rightParams);
        } else {
            parentLayout.addView(leftView, rightIndex, rightParams);
            parentLayout.addView(rightView, leftIndex, leftParams);
        }
    }
}

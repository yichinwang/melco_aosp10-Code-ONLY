/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.animation;

import android.animation.Animator;
import androidx.annotation.NonNull;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;

import java.util.concurrent.CompletableFuture;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 19.05.20
 */
final class VisibilityAnimation {

    private static final int ANIMATION_DURATION = 400;

    private final MainThreadExecutor mMainThreadExecutor;

    VisibilityAnimation() {
        mMainThreadExecutor = new MainThreadExecutor();
    }


    CompletableFuture<Void> show(@NonNull final View widgetView) {
        CompletableFuture<Void> result = new CompletableFuture<>();

        CompletableFuture.runAsync(() ->
                widgetView
                        .animate()
                        .setDuration(ANIMATION_DURATION)
                        .translationX(0)
                        .translationY(0)
                        .setListener(new Animator.AnimatorListener() {
                            @Override
                            public void onAnimationStart(Animator animation) {

                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                result.complete(null);
                            }

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                result.complete(null);
                            }

                            @Override
                            public void onAnimationRepeat(Animator animation) {

                            }
                        }), mMainThreadExecutor);

        return result;
    }

    CompletableFuture<Void> hide(@NonNull final View widgetView) {
        CompletableFuture<Void> result = new CompletableFuture<>();

        CompletableFuture.runAsync(() ->
                widgetView
                        .animate()
                        .setDuration(ANIMATION_DURATION)
                        .translationX(getHideTranslationX(widgetView))
                        .translationY(getHideTranslationY(widgetView))
                        .setListener(new Animator.AnimatorListener() {
                            @Override
                            public void onAnimationStart(Animator animation) {

                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                result.complete(null);
                            }

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                result.complete(null);
                            }

                            @Override
                            public void onAnimationRepeat(Animator animation) {

                            }
                        }), mMainThreadExecutor);

        return result;
    }

    private int getHideTranslationX(@NonNull final View widgetView) {
        int parentViewWidth = ((View) widgetView.getParent()).getWidth();
        int translationX;

        if (isLeftView(widgetView)) {
            translationX = -parentViewWidth / 2;
        } else if (isRightView(widgetView)) {
            translationX = parentViewWidth / 2;
        } else {
            translationX = 0;
        }

        return translationX;
    }

    private int getHideTranslationY(@NonNull final View widgetView) {
        int parentViewHeight = ((View) widgetView.getParent()).getHeight();
        int translationY;

        if (isLeftView(widgetView) || isRightView(widgetView)) {
            translationY = 0;
        } else {
            translationY = -parentViewHeight;
        }

        return translationY;
    }

    private boolean isLeftView(@NonNull final View widgetView) {
        ViewParent parent = widgetView.getParent();
        ViewGroup parentViewGroup = (ViewGroup) parent;

        int parentViewPadding = parentViewGroup.getPaddingRight();

        return (Math.abs(widgetView.getLeft()) - parentViewPadding) <= 0;
    }

    private boolean isRightView(@NonNull final View widgetView) {
        ViewParent parent = widgetView.getParent();
        ViewGroup parentViewGroup = (ViewGroup) parent;

        int parentViewWidth = parentViewGroup.getWidth();
        int parentViewPadding = parentViewGroup.getPaddingRight();

        return (Math.abs(widgetView.getRight()) + parentViewPadding) >= parentViewWidth;
    }
}
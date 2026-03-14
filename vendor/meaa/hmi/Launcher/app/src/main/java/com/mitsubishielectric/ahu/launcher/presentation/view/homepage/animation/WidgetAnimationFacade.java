/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.animation;

import androidx.annotation.NonNull;
import android.view.View;

import java.util.concurrent.CompletableFuture;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 27.05.20
 */
public final class WidgetAnimationFacade {

    private final VisibilityAnimation mVisibilityAnimation;
    private final SwapAnimation mSwapAnimation;
    private final PushAnimation mPushAnimation;

    public WidgetAnimationFacade() {
        mVisibilityAnimation = new VisibilityAnimation();
        mSwapAnimation = new SwapAnimation();
        mPushAnimation = new PushAnimation();
    }

    public CompletableFuture<Void> hide(@NonNull final View widgetView) {
        return mVisibilityAnimation.hide(widgetView);
    }

    public CompletableFuture<Void> show(@NonNull final View widgetView) {
        return mVisibilityAnimation.show(widgetView);
    }

    public void swap(@NonNull final View widgetViewLeft, @NonNull final View widgetViewRight) {
        mSwapAnimation.start(widgetViewLeft, widgetViewRight);
    }

    public void push(@NonNull final View widgetViewLeft, @NonNull final View widgetViewRight) {
        mPushAnimation.start(widgetViewLeft, widgetViewRight);
    }
}

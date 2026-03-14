/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.animation;

import android.content.Context;
import android.graphics.Rect;
import androidx.annotation.NonNull;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.ReorderPagesAdapter;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.07.20
 */
final class LaunchAnimationHelper extends BaseAnimationHelper {

    private static String TAG = LaunchAnimationHelper.class.getSimpleName();

    private static final int DURATION_LAUNCH = 400;
    private static final int DURATION_LAUNCH_OFFSET = 400;

    LaunchAnimationHelper(final Context context) {
        super(context);
    }

    @Override
    protected void startAnimation(@NonNull final ReorderPagesAdapter.ViewHolder viewHolder) {
        String logString = String.format(Locale.US, "startAnimation(%d)", viewHolder.getIndex());
        GLog.d(TAG, logString);

        int pagePreviewPosition = viewHolder.getAdapterPosition();
        Rect pageRect = getHomePagesManager().getHomePageContentRect(pagePreviewPosition);
        Rect pagePreviewRect = calculatePagePreviewRect(viewHolder);

        GLog.d(TAG, "startAnimation(): pagePreviewPosition = " + pagePreviewPosition);
        GLog.d(TAG, "startAnimation(): pagePreviewRect = " + pagePreviewRect);
        GLog.d(TAG, "startAnimation(): pageRect = " + pageRect);

        ScaleAnimation scaleAnimation = getLinkedScaleAnimation(pageRect, pagePreviewRect);
        TranslateAnimation translateAnimation = getLinkedTranslationAnimation(pageRect, pagePreviewRect);

        AnimationSet animationSet = new AnimationSet(true);
        animationSet.addAnimation(scaleAnimation);
        animationSet.addAnimation(translateAnimation);

        animationSet.setStartOffset(DURATION_LAUNCH_OFFSET);
        animationSet.setDuration(DURATION_LAUNCH);

        if (pagePreviewPosition == getHomePagesManager().getCurrentPageIndex()) {
            setLaunchAnimationListener(animationSet);
        }

        viewHolder.itemView.startAnimation(animationSet);
    }

    /**
     * @param pageRect - rectangle of a page in ViewPager
     * @param pagePreviewRect - rectangle of a page in RecyclerView
     */
    private ScaleAnimation getLinkedScaleAnimation(final Rect pageRect,
                                                   final Rect pagePreviewRect) {
        GLog.d(TAG, "getLinkedScaleAnimation(): pageRect = " + pageRect);
        GLog.d(TAG, "getLinkedScaleAnimation(): pagePreviewRect = " + pagePreviewRect);

        return new ScaleAnimation(
                (float) pageRect.width() / pagePreviewRect.width(), 1F,
                (float) pageRect.height() / pagePreviewRect.height(), 1F,
                Animation.ABSOLUTE, getHomePageImagePadding().left,
                Animation.ABSOLUTE, getHomePageImagePadding().bottom);
    }

    /**
     * @param pageRect - rectangle of a page in ViewPager
     * @param pagePreviewRect - rectangle of a page in RecyclerView
     */
    private TranslateAnimation getLinkedTranslationAnimation(final Rect pageRect,
                                                             final Rect pagePreviewRect) {
        GLog.d(TAG, "getLinkedTranslationAnimation(): pageRect = " + pageRect);
        GLog.d(TAG, "getLinkedTranslationAnimation(): pagePreviewRect = " + pagePreviewRect);

        return new TranslateAnimation(
                pageRect.left - pagePreviewRect.left, 0F,
                pageRect.top - pagePreviewRect.top, 0F);
    }

    private void setLaunchAnimationListener(@NonNull final AnimationSet animationSet) {
        String logString = String.format(Locale.US, "setLaunchAnimationListener(%s)", animationSet);
        GLog.d(TAG, logString);

        animationSet.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationEnd(final Animation animation) {
                GLog.d(TAG, "onLaunchAnimationFinished");
                onAnimationFinished();
            }

            @Override
            public void onAnimationStart(final Animation animation) { }
            @Override
            public void onAnimationRepeat(final Animation animation) { }
        });
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.animation;

import android.content.Context;
import android.graphics.Rect;
import androidx.annotation.NonNull;
import android.view.animation.AlphaAnimation;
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
final class CloseAnimationHelper extends BaseAnimationHelper {

    private static String TAG = CloseAnimationHelper.class.getSimpleName();

    private static final int DURATION_CLOSE = 400;
    private static final int DURATION_CLOSE_OFFSET = 0;

    private CurrentPageIndex mCurrentPageIndex;

    CloseAnimationHelper(final Context context) {
        super(context);
    }

    void setCurrentPageIndex(@NonNull final CurrentPageIndex currentPageIndex) {
        mCurrentPageIndex = currentPageIndex;
    }

    @Override
    protected void startAnimation(@NonNull final ReorderPagesAdapter.ViewHolder viewHolder) {
        String logString = String.format(Locale.US, "startAnimation(%d)", viewHolder.getIndex());
        GLog.d(TAG, logString);

        if (mCurrentPageIndex != null) {
            startCancelAnimation(viewHolder);
        } else {
            int currentPageIndex = getHomePagesManager().getCurrentPageIndex();
            boolean notifyAfterCloseFinished = viewHolder.getIndex() == currentPageIndex;
            startLinkedAnimation(viewHolder, notifyAfterCloseFinished);
        }
    }

    /**
     * Starts transforming animation.
     * A pagePreview (viewHolder in RecyclerView) transforms into page (Fragment in ViewPager)
     *
     * @param viewHolder               -  pagePreview (ViewHolder in RecyclerView)
     * @param notifyAfterCloseFinished - if true mListener will be notified about finished animation
     */
    private void startLinkedAnimation(@NonNull final ReorderPagesAdapter.ViewHolder viewHolder,
                                      boolean notifyAfterCloseFinished) {
        String logString = String.format(Locale.US, "startLinkedAnimation(%d, %b)",
                viewHolder.getIndex(), notifyAfterCloseFinished);
        GLog.d(TAG, logString);

        Rect pagePreviewRect = calculatePagePreviewRect(viewHolder);
        Rect pageRect = getHomePagesManager().getHomePageContentRect(viewHolder.getIndex());

        final AnimationSet animationSet = getLinkedAnimation(pagePreviewRect, pageRect);
        if (notifyAfterCloseFinished) {
            setCloseAnimationListener(animationSet);
        }
        viewHolder.itemView.startAnimation(animationSet);
    }

    /**
     * Creates AnimationSet for transforming
     * pagePreview (ViewHolder in RecyclerView) into page (Fragment in ViewPager)
     *
     * @param pagePreviewRect - rectangle of a pagePreview (in RecyclerView)
     * @param pageRect        - rectangle of a page (in ViewPager)
     */
    private AnimationSet getLinkedAnimation(final Rect pagePreviewRect,
                                            final Rect pageRect) {
        GLog.d(TAG, "getLinkedAnimation(): pagePreviewRect = " + pagePreviewRect);
        GLog.d(TAG, "getLinkedAnimation(): pageRect = " + pageRect);

        ScaleAnimation scaleAnimation = getLinkedScaleAnimation(pagePreviewRect, pageRect);
        TranslateAnimation translateAnimation = getLinkedTranslationAnimation(pagePreviewRect, pageRect);

        AnimationSet animationSet = new AnimationSet(true);
        animationSet.addAnimation(scaleAnimation);
        animationSet.addAnimation(translateAnimation);

        animationSet.setStartOffset(DURATION_CLOSE_OFFSET);
        animationSet.setDuration(DURATION_CLOSE);
        animationSet.setFillAfter(true);

        return animationSet;
    }

    /**
     * @param pagePreviewRect - rectangle of a pagePreview (ViewHolder in RecyclerView)
     * @param pageRect        - rectangle of a page (Fragment in ViewPager)
     */
    private ScaleAnimation getLinkedScaleAnimation(final Rect pagePreviewRect,
                                                   final Rect pageRect) {
        GLog.d(TAG, "getLinkedScaleAnimation: pagePreviewRect = " + pagePreviewRect);
        GLog.d(TAG, "getLinkedScaleAnimation: pageRect = " + pageRect);

        return new ScaleAnimation(
                1F, (float) pageRect.width() / pagePreviewRect.width(),
                1F, (float) pageRect.height() / pagePreviewRect.height(),
                Animation.ABSOLUTE, getHomePageImagePadding().left,
                Animation.ABSOLUTE, getHomePageImagePadding().bottom);
    }

    /**
     * @param pagePreviewRect - rectangle of a pagePreview (ViewHolder in RecyclerView)
     * @param pageRect        - rectangle of a page (Fragment in ViewPager)
     */
    private TranslateAnimation getLinkedTranslationAnimation(final Rect pagePreviewRect,
                                                             final Rect pageRect) {
        GLog.d(TAG, "getLinkedTranslationAnimation: pagePreviewRect = " + pagePreviewRect);
        GLog.d(TAG, "getLinkedTranslationAnimation: pageRect = " + pageRect);

        return new TranslateAnimation(
                0F, pageRect.left - pagePreviewRect.left,
                0F, pageRect.top - pagePreviewRect.top);
    }

    private void setCloseAnimationListener(@NonNull final AnimationSet animationSet) {
        String logString = String.format(Locale.US, "setCloseAnimationListener(%s)", animationSet);
        GLog.d(TAG, logString);

        animationSet.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationEnd(final Animation animation) {
                GLog.d(TAG, "onCloseAnimationFinished");
                onAnimationFinished();
            }

            @Override
            public void onAnimationStart(final Animation animation) {
            }

            @Override
            public void onAnimationRepeat(final Animation animation) {
            }
        });
    }

    /**
     * In case reordering was cancelled all pagePreviews (except currentPage) dissipate
     * CurrentPage pagePreview (in RecyclerView) transitions into page (in ViewPager)
     *
     * @param viewHolder
     */
    private void startCancelAnimation(@NonNull final ReorderPagesAdapter.ViewHolder viewHolder) {
        String logString = String.format(Locale.US, "startCancelAnimation(%d)", viewHolder.getIndex());
        GLog.d(TAG, logString);

        if (viewHolder.getIndex() == mCurrentPageIndex.getPagePreviewIndex()) {
            Rect pagePreviewRect = calculatePagePreviewRect(viewHolder);
            Rect pageRect = getHomePagesManager().getHomePageContentRect(mCurrentPageIndex.getPageIndex());

            final AnimationSet animationSet = getLinkedAnimation(pagePreviewRect, pageRect);
            setCloseAnimationListener(animationSet);
            viewHolder.itemView.startAnimation(animationSet);
        } else {
            startDissipateAnimation(viewHolder);
        }
    }

    /**
     * Dissipates pagePreview (ViewHolder in RecyclerView): scaleDown + fadeOut
     *
     * @param viewHolder
     */
    private void startDissipateAnimation(final ReorderPagesAdapter.ViewHolder viewHolder) {
        String logString = String.format(Locale.US, "startDissipateAnimation(%d)", viewHolder.getIndex());
        GLog.d(TAG, logString);

        AnimationSet animationSet = new AnimationSet(true);
        animationSet.addAnimation(getDissipateScaleAnimation());
        animationSet.addAnimation(getDissipateAlphaAnimation());

        animationSet.setStartOffset(DURATION_CLOSE_OFFSET);
        animationSet.setDuration(DURATION_CLOSE);
        animationSet.setFillAfter(true);

        viewHolder.itemView.startAnimation(animationSet);
    }

    private ScaleAnimation getDissipateScaleAnimation() {
        GLog.d(TAG, "getDissipateScaleAnimation()");

        return new ScaleAnimation(
                1F, 0F,
                1F, 0F,
                Animation.RELATIVE_TO_SELF, 0.5F,
                Animation.RELATIVE_TO_SELF, 0.5F);
    }

    private AlphaAnimation getDissipateAlphaAnimation() {
        GLog.d(TAG, "getDissipateScaleAnimation()");

        return new AlphaAnimation(1F, 0F);
    }
}


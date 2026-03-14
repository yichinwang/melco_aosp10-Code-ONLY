/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.view.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import androidx.annotation.NonNull;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Utils;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 14.06.19.
 */
public class IconTitleAnimation implements NavBarItemTitleAnimation {

    private static final String TAG = IconTitleAnimation.class.getSimpleName();

    public static final double HIDE_ALPHA = 0.f;
    public static final double SHOW_ALPHA = 1.f;
    private static final int DURATION_ANIMATION_TITLE = 300;

    private double mIconOffset = 0;
    private double mTitleOffset = 0;

    private Animator mPreviousAnimator;

    @NonNull
    private final TextView mTitleView;
    @NonNull
    private final View mIconView;
    private EState mEState;
    private boolean mIsTitleAnimationEnable;

    public IconTitleAnimation(@NonNull TextView mTitleView, @NonNull View mIconView) {
        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, "TitleIconAnimation: CONSTRUCTOR");
        }
        this.mTitleView = mTitleView;
        this.mIconView = mIconView;
        mEState = EState.Undefined;
    }

    @Override
    public void startTitleHidingAnimation() {
        if (Utils.isDebug(TAG)) {
            String message = "startTitleHidingAnimation: viewHolder: %s; iconView: %s: mEState:%s";
            GLog.d(TAG, String.format(message, mTitleView, mIconView, mEState));
        }
        if (mEState.equals(EState.HideTitle)) {
            GLog.d(TAG, "startTitleHidingAnimation: SKIP title already hide");
            return;
        }
        mEState = EState.HideTitle;
        cancelPreviousAnimation();

        if (!mIsTitleAnimationEnable) {
            apply(false);
            return;
        }

        final double titleTranslationTo = mTitleOffset;
        final double titleTranslationFrom = mTitleView.getTranslationY();
        final double titleAlphaFrom = mTitleView.getAlpha();

        final int duration = (int) (Math.abs(titleTranslationTo - titleTranslationFrom) / mTitleOffset * DURATION_ANIMATION_TITLE);

        mTitleView.setVisibility(View.VISIBLE);

        Animator animator = createAnimator(
                mIconView.getTranslationY(),
                0.0f,
                titleTranslationFrom,
                titleTranslationTo,
                titleAlphaFrom,
                HIDE_ALPHA,
                duration
        );

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                mPreviousAnimator = null;
                mTitleView.setVisibility(View.GONE);
            }
        });

        animator.start();
        mPreviousAnimator = animator;
    }

    @Override
    public void startTitleShowingAnimation() {
        if (Utils.isDebug(TAG)) {
            String message = "startTitleShowingAnimation: viewHolder: %s; iconView: %s: mEState: %S; mIsWithAnimation:%b";
            GLog.d(TAG, String.format(message, mTitleView, mIconView, mEState, mIsTitleAnimationEnable));
        }
        if (mEState.equals(EState.ShowTitle)) {
            GLog.d(TAG, "startTitleShowingAnimation: SKIP title already show");
            return;
        }
        mEState = EState.ShowTitle;

        cancelPreviousAnimation();

        if (!mIsTitleAnimationEnable) {
            apply(true);
            return;
        }

        final double titleTranslationTo = 0.0f ;
        final double titleTranslationFrom = mTitleView.getTranslationY();
        final double titleAlphaFrom = mTitleView.getAlpha();
        final int duration = (int) (Math.abs(titleTranslationTo - titleTranslationFrom) / mTitleOffset * DURATION_ANIMATION_TITLE);

        mTitleView.setVisibility(View.VISIBLE);

        Animator animator = createAnimator(
                mIconView.getTranslationY(),
                -mIconOffset,
                titleTranslationFrom,
                titleTranslationTo,
                titleAlphaFrom,
                SHOW_ALPHA,
                duration
        );

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                mPreviousAnimator = null;
            }
        });

        animator.start();
        mPreviousAnimator = animator;

    }

    private void cancelPreviousAnimation() {
        if (mPreviousAnimator != null) {
            mPreviousAnimator.cancel();
        }
    }

    private Animator createAnimator(
            double imageTranslationFrom,
            double imageTranslationTo,
            double titleTranslationFrom,
            double titleTranslationTo,
            double titleAlphaFrom,
            double titleAlphaTo,
            int duration) {

        final ObjectAnimator transition = ObjectAnimator.ofFloat(mIconView, View.TRANSLATION_Y, (float) imageTranslationFrom, (float) imageTranslationTo);
        final ObjectAnimator alpha = ObjectAnimator.ofFloat(mTitleView, View.ALPHA, (float) titleAlphaFrom, (float) titleAlphaTo);
        final ObjectAnimator transitionTitle = ObjectAnimator.ofFloat(mTitleView, View.TRANSLATION_Y, (float) titleTranslationFrom, (float) titleTranslationTo);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(transition, alpha, transitionTitle);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.setDuration(duration);

        return animatorSet;

    }

    @Override
    public void setup(boolean isSelected, int parentViewHeight) {

        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, String.format("setup: show: %b; parentViewHeight: %d, mIsSelected=%b; mIsWithAnimation: %b",
                    isSelected, parentViewHeight, mEState, mIsTitleAnimationEnable));
        }
        double gap3 = (parentViewHeight - mIconView.getHeight() - mTitleView.getHeight()) / 3.0f;
        double gap2 = (parentViewHeight - mIconView.getHeight()) / 2.0f;

        mIconOffset = (gap2 - gap3) * 0.8f;
        mTitleOffset = parentViewHeight - mTitleView.getTop();

        mEState = EState.Undefined;
        apply(isSelected);
    }

    @Override
    public void setTitleAnimationEnable(boolean titleAnimationEnable) {
        mIsTitleAnimationEnable = titleAnimationEnable;
    }

    private void apply(boolean isSelected) {
        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, "apply: mEState:" + mEState + "; new:" + isSelected);
        }
        if (mPreviousAnimator != null && mPreviousAnimator.isRunning()) {
            GLog.d(TAG, "apply: SKIP animation in progress");
            return;
        }

        if (isSelected) {
            mTitleView.setVisibility(View.VISIBLE);
            mTitleView.setAlpha((float) SHOW_ALPHA);
            mIconView.setTranslationY((float) -mIconOffset);
            mTitleView.setTranslationY(0.0f);
        } else {
            mTitleView.setVisibility(View.INVISIBLE);
            mTitleView.setAlpha((float) HIDE_ALPHA);
            mIconView.setTranslationY(0.0f);
            mTitleView.setTranslationY((float) mTitleOffset);
        }
    }

    private enum EState {
        Undefined,
        ShowTitle,
        HideTitle
    }
}

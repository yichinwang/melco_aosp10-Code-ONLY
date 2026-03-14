/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.statusbar.volume;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import android.app.Dialog;
import android.view.View;

final class VolumeDialogAnimator {
    private static final String TAG = VolumeDialogAnimator.class.getSimpleName();

    private static final double ANIMATION_SCALE = 1.0f;

    private Dialog mDialog;
    private View mDialogView;
    private Callback mCallback;

    private boolean mAnimating;  // show or dismiss animation is running
    private boolean mShowing;  // show animation is running
    private boolean mDismissing;  // dismiss animation is running

    public VolumeDialogAnimator(Dialog volumeDialog, View dialogView, Callback callback) {
        mDialog = volumeDialog;
        mDialogView = dialogView;
        mCallback = callback;
        if (mDialog != null) {
            mDialog.setOnShowListener(dialog -> {
                if (mDialogView != null) {
                    final int h = mDialogView.getHeight();
                    mDialogView.setTranslationY(-h);
                    startShowAnimation();
                }
            });
        }
    }

    public boolean isAnimating() {
        return mAnimating;
    }

    private void setShowing(boolean showing) {
        if (showing == mShowing) return;
        mShowing = showing;
        GLog.d(TAG, "mShowing = " + mShowing);
        updateAnimating();
    }

    private void setDismissing(boolean dismissing) {
        if (dismissing == mDismissing) return;
        mDismissing = dismissing;
        GLog.d(TAG, "mDismissing = " + mDismissing);
        updateAnimating();
    }

    private void updateAnimating() {
        final boolean animating = mShowing || mDismissing;
        if (animating == mAnimating) return;
        mAnimating = animating;
        GLog.d(TAG, "mAnimating = " + mAnimating);
        if (mCallback != null) {
            mCallback.onAnimatingChanged(mAnimating);
        }
    }

    public void startShow() {
        GLog.d(TAG, "startShow");
        if (mShowing || mDialog == null || mDialogView == null) {
            GLog.d(TAG, "startShow skip");
            return;
        }
        setShowing(true);
        if (mDismissing) {
            mDialogView.animate().cancel();
            setDismissing(false);
            startShowAnimation();
            return;
        }
        GLog.d(TAG, "mDialog.show()");
        mDialog.show();
    }

    private void startShowAnimation() {
        GLog.d(TAG, "startShowAnimation");
        mDialogView.animate()
                .translationY(0)
                .setDuration(scaledDuration(300))
                .setInterpolator(new LogDecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    private boolean mCancelled;

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (mCancelled) return;
                        GLog.d(TAG, "show.onAnimationEnd");
                        setShowing(false);
                    }
                    @Override
                    public void onAnimationCancel(Animator animation) {
                        GLog.d(TAG, "show.onAnimationCancel");
                        mCancelled = true;
                    }
                })
                .start();
    }

    public void startDismiss() {
        GLog.d(TAG, "startDismiss");
        if (mDismissing || mDialogView == null) {
            GLog.d(TAG, "startDismiss skip");
            return;
        }
        setDismissing(true);
        if (mShowing) {
            mDialogView.animate().cancel();
            setShowing(false);
        }
        mDialogView.animate()
                .translationY(-mDialogView.getHeight())
                .setDuration(scaledDuration(250))
                .setInterpolator(new LogAccelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    private boolean mCancelled;
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (mCancelled || mDialog == null) {
                            GLog.d(TAG, "dismiss.onAnimationEnd: skip");
                            return;
                        }
                        GLog.d(TAG, "dismiss.onAnimationEnd");
                        mDialog.dismiss();
                        setDismissing(false);
                    }
                    @Override
                    public void onAnimationCancel(Animator animation) {
                        GLog.d(TAG, "dismiss.onAnimationCancel");
                        mCancelled = true;
                    }
                }).start();
    }

    private static int scaledDuration(int base) {
        return (int) (base * ANIMATION_SCALE);
    }

    public void clear() {
        GLog.d(TAG, "clear: ");
        if (mDialog != null) {
            mDialog.setOnShowListener(null);
            mDialog.dismiss();
            mDialog = null;
        }
        if (mDialogView != null) {
            mDialogView.animate().cancel();
            mDialogView = null;
        }
        mCallback = null;
    }

    public static final class LogDecelerateInterpolator implements TimeInterpolator {
        private final double mBase;
        private final double mDrift;
        private final double mTimeScale;
        private final double mOutputScale;

        public LogDecelerateInterpolator() {
            this(400f, 1.4f, 0);
        }

        private LogDecelerateInterpolator(float base, float timeScale, float drift) {
            mBase = base;
            mDrift = drift;
            mTimeScale = 1d / timeScale;

            mOutputScale = 1d / computeLog(1f);
        }

        private float computeLog(float t) {
            return (float) (1f - Math.pow(mBase, -t * mTimeScale) + (mDrift * t));
        }

        @Override
        public float getInterpolation(float t) {
            return (float) (computeLog(t) * mOutputScale);
        }
    }

    public static final class LogAccelerateInterpolator implements TimeInterpolator {
        private final int mBase;
        private final int mDrift;
        private final double mLogScale;

        public LogAccelerateInterpolator() {
            this(100, 0);
        }

        private LogAccelerateInterpolator(int base, int drift) {
            mBase = base;
            mDrift = drift;
            mLogScale = 1d / computeLog(1, mBase, mDrift);
        }

        private static double computeLog(double t, int base, int drift) {
            return -Math.pow(base, -t) + 1 + (drift * t);
        }

        @Override
        public float getInterpolation(float t) {
            return (float) (1d - computeLog(1d - t, mBase, mDrift) * mLogScale);
        }
    }

    interface Callback {
        void onAnimatingChanged(boolean animating);
    }
}

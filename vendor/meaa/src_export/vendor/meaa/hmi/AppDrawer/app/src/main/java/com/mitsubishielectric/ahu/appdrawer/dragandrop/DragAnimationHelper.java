/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.dragandrop;

import android.animation.Animator;
import android.content.Context;
import android.graphics.Rect;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 07.07.20
 */
public class DragAnimationHelper {

    private static final String TAG = DragAnimationHelper.class.getSimpleName();

    static final int ANIMATION_DURATION = 400;

    private final ImageView mAnimatedView;
    private final Rect mRootRect;

    public DragAnimationHelper(Context context, final Rect rootRect) {
        mAnimatedView = new ImageView(context);
        mAnimatedView.setZ(20);
        mAnimatedView.setVisibility(View.GONE);

        mRootRect = rootRect;
    }

    /**
     * Returns a View that is to be animated
     *
     * @return
     */
    public ImageView getAnimatedView() {
        return mAnimatedView;
    }

    /**
     * Animate DragEvent.ACTION_DROP event
     *
     * @param dragView   - the original View that was used in DRAG_START
     * @param shadowRect - Rectangle of DragShadow in absolute coordinates on the screen
     * @param targetRect - Target rectangle where DragShadow should smoothly transition to
     *                   in absolute coordinates on the screen
     */
    void animateDropView(View dragView, Rect shadowRect, Rect targetRect) {
        String logString = String.format(Locale.US, "animateDropView(%s, %s, %s)",
                dragView, shadowRect, targetRect);
        GLog.d(TAG, logString);

        mAnimatedView.setX((float)(shadowRect.left - mRootRect.left));
        mAnimatedView.setY((float)(shadowRect.top - mRootRect.top));
        mAnimatedView
                .animate()
                .x((float)(targetRect.left - mRootRect.left))
                .y((float)(targetRect.top - mRootRect.top))
                .setDuration(ANIMATION_DURATION)
                .setInterpolator(new AccelerateDecelerateInterpolator()).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(final Animator animation) {
                GLog.d(TAG, "onAnimationStart()");
                mAnimatedView.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationEnd(final Animator animation) {
                GLog.d(TAG, "onAnimationEnd()");
                dragView.setAlpha(1F);
                mAnimatedView.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationCancel(final Animator animation) {
                GLog.d(TAG, "onAnimationCancel()");
                dragView.setAlpha(1F);
                mAnimatedView.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(final Animator animation) {
                GLog.d(TAG, "onAnimationRepeat()");
            }
        });
    }

}

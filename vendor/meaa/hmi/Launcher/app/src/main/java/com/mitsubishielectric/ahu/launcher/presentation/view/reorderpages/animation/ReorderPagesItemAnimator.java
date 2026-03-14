/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.animation;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.ReorderPagesAdapter;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 30.06.20
 */

/**
 * This ItemAnimator is used ONLY for RecyclerView appearance and disappearance.
 */
public class ReorderPagesItemAnimator extends DefaultItemAnimator {

    private static String TAG = ReorderPagesItemAnimator.class.getSimpleName();

    private final LaunchAnimationHelper mLaunchAnimationHelper;
    private final CloseAnimationHelper mCloseAnimationHelper;

    public interface Listener {
        void onAnimationFinished();
    }

    public ReorderPagesItemAnimator(@NonNull final Context context) {
        mLaunchAnimationHelper = new LaunchAnimationHelper(context);
        mCloseAnimationHelper = new CloseAnimationHelper(context);
    }

    public void setLaunchListener(@NonNull final Listener listener) {
        String logString = String.format(Locale.US, "setLaunchListener(%s)", listener);
        GLog.d(TAG, logString);

        mLaunchAnimationHelper.setListener(listener);
    }

    public void setCloseListener(@NonNull final Listener listener) {
        String logString = String.format(Locale.US, "setCloseListener(%s)", listener);
        GLog.d(TAG, logString);

        mCloseAnimationHelper.setListener(listener);
    }

    public void setCurrentPageIndex(@NonNull final CurrentPageIndex currentPageIndex) {
        String logString = String.format(Locale.US, "setCurrentPageIndex(%s)", currentPageIndex);
        GLog.d(TAG, logString);

        mCloseAnimationHelper.setCurrentPageIndex(currentPageIndex);
    }

    @Override
    public boolean animateAppearance(@NonNull final RecyclerView.ViewHolder viewHolder,
                                     @Nullable final ItemHolderInfo preLayoutInfo,
                                     @NonNull final ItemHolderInfo postLayoutInfo) {
        GLog.d(TAG, "animateAppearance()");

        if (viewHolder instanceof ReorderPagesAdapter.ViewHolder) {
            mLaunchAnimationHelper.startAnimation((ReorderPagesAdapter.ViewHolder) viewHolder);
            return true;
        } else {
            dispatchAnimationFinished(viewHolder);
            return false;
        }
    }

    @Override
    public boolean animateDisappearance(@NonNull final RecyclerView.ViewHolder viewHolder,
                                        @NonNull final ItemHolderInfo preLayoutInfo,
                                        @Nullable final ItemHolderInfo postLayoutInfo) {
        GLog.d(TAG, "animateDisappearance()");

        if (viewHolder instanceof ReorderPagesAdapter.ViewHolder) {
            mCloseAnimationHelper.startAnimation((ReorderPagesAdapter.ViewHolder) viewHolder);
            return true;
        } else {
            dispatchAnimationFinished(viewHolder);
            return false;
        }
    }
}

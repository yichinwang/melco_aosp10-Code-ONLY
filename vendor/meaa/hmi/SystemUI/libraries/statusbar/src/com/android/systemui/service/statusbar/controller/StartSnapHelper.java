/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.controller;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.OrientationHelper;
import androidx.recyclerview.widget.RecyclerView;

import android.util.LayoutDirection;
import android.view.View;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by sergii.muzychuk@globallogic.com on 20.09.21.
 */
class StartSnapHelper extends LinearSnapHelper {

    private static final String TAG = StartSnapHelper.class.getSimpleName();
    private static final boolean DEBUG = false;

    private OrientationHelper mHorizontalHelper;
    private final boolean mIsLeftToRight;

    StartSnapHelper(boolean isLeftToRight) {
        mIsLeftToRight = isLeftToRight;
    }

    @Override
    public int[] calculateDistanceToFinalSnap(@NonNull RecyclerView.LayoutManager layoutManager,
                                              @NonNull View targetView) {
        int[] out = new int[2];

        if (layoutManager.canScrollHorizontally()) {
            out[0] = distanceToStart(targetView, getHorizontalHelper(layoutManager));
        }

        return out;
    }

    @Override
    public View findSnapView(RecyclerView.LayoutManager layoutManager) {

        if (layoutManager.canScrollHorizontally()) {
            return getStartView((LinearLayoutManager) layoutManager);
        }

        return null;
    }

    private View getStartView(LinearLayoutManager layoutManager) {
        int firstVisible = layoutManager.findFirstVisibleItemPosition();

        if (firstVisible == RecyclerView.NO_POSITION) {
            return null;
        }

        OrientationHelper orientationHelper = getHorizontalHelper(layoutManager);
        View view = layoutManager.findViewByPosition(firstVisible);
        int decoratedViewEnd = orientationHelper.getDecoratedEnd(view);
        int decoratedMeasure = orientationHelper.getDecoratedMeasurement(view);
        int totalSpace = orientationHelper.getTotalSpace();

        if (DEBUG) {
            int decoratedStart = orientationHelper.getDecoratedStart(view);
            int endAfterPadding = orientationHelper.getEndAfterPadding();
            int startAfterPadding = orientationHelper.getStartAfterPadding();
            int end = orientationHelper.getEnd();
            GLog.d(TAG, "view = " + view + "\n *" + "\n"
                    + "decoratedStart =" + decoratedStart + "\n"
                    + "decoratedViewEnd =" + decoratedViewEnd + "\n"
                    + "decoratedMeasure =" + decoratedMeasure + "\n"
                    + "endAfterPadding =" + endAfterPadding + "\n"
                    + "startAfterPadding =" + startAfterPadding + "\n"
                    + "totalSpace =" + totalSpace + "\n"
                    + "end =" + end
                    + "\n *");
        }
        if (mIsLeftToRight) {
            if (decoratedViewEnd >=
                    orientationHelper.getDecoratedMeasurement(view) / 2) {
                return view;
            }
        } else {
            if (decoratedViewEnd <=
                    orientationHelper.getTotalSpace() + decoratedMeasure / 2) {
                return view;
            }
        }
        firstVisible = layoutManager.findFirstCompletelyVisibleItemPosition();
        return layoutManager.findViewByPosition(firstVisible);
    }

    private int distanceToStart(View targetView, OrientationHelper helper) {
        if (mIsLeftToRight) {
            return helper.getDecoratedStart(targetView) - helper.getStartAfterPadding();
        } else {
            return helper.getDecoratedEnd(targetView) - helper.getEndAfterPadding();
        }
    }

    private OrientationHelper getHorizontalHelper(RecyclerView.LayoutManager layoutManager) {
        if (mHorizontalHelper == null) {
            mHorizontalHelper = OrientationHelper.createHorizontalHelper(layoutManager);
        }
        return mHorizontalHelper;
    }
}


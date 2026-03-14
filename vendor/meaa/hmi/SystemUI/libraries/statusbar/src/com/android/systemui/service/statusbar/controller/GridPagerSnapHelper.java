/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.controller;

import android.graphics.PointF;
import android.util.DisplayMetrics;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;

import com.android.systemui.service.statusbar.utils.OrientationHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */

public class GridPagerSnapHelper extends SnapHelper {
    private static final String TAG = GridPagerSnapHelper.class.getSimpleName();
    private static final int MAX_SCROLL_ON_FLING_DURATION = 50; // ms
    private static final int DEFAULT_ROW = 1;
    private static final int DEFAULT_COLUMN = 1;
    private final boolean mIsLeftToRight;

    // Orientation helpers are lazily created per LayoutManager.
    @Nullable
    private OrientationHelper mVerticalHelper;
    @Nullable
    private OrientationHelper mHorizontalHelper;

    private int mRow = DEFAULT_ROW;
    private int mColumn = DEFAULT_COLUMN;


    public GridPagerSnapHelper(boolean isLeftToRight) {
        mIsLeftToRight = isLeftToRight;
    }

    public GridPagerSnapHelper setRow(int row) {
        GLog.d(TAG, "setRow(): " + row);
        if (mRow <= 0) {
            GLog.w(TAG, "Set row count < 0 : " + row);
            throw new IllegalArgumentException("Row count must be greater than zero");
        }
        mRow = row;
        return this;
    }

    public GridPagerSnapHelper setColumn(int column) {
        GLog.d(TAG, "setColumn(): " + column);
        if (mColumn <= 0) {
            GLog.w(TAG, "Set column count < 0 : " + column);
            throw new IllegalArgumentException("Column count must be greater than zero");
        }
        mColumn = column;
        return this;
    }

    @Nullable
    @Override
    public int[] calculateDistanceToFinalSnap(@NonNull RecyclerView.LayoutManager layoutManager, @NonNull View targetView) {
        int[] out = new int[2];
        if (layoutManager.canScrollHorizontally()) {
            out[0] = distanceToCenter(layoutManager, targetView,
                    getHorizontalHelper(layoutManager));
        }

        if (layoutManager.canScrollVertically()) {
            out[1] = distanceToCenter(layoutManager, targetView,
                    getVerticalHelper(layoutManager));
        }

        return out;
    }

    private int distanceToCenter(@NonNull RecyclerView.LayoutManager layoutManager,
                                 @NonNull View targetView, OrientationHelper helper) {
        if (layoutManager.canScrollHorizontally()) {
            int totalWidth = mRecyclerView.getWidth();

            int columnWidth = totalWidth / mColumn;

            int position = layoutManager.getPosition(targetView);
            int pageIndex = pageIndex(position);

            int currentPageStart = pageIndex * countOfPage();

            int distance;
            if (mIsLeftToRight) {
                distance = ((position - currentPageStart) / mRow) * columnWidth;
            } else {
                distance = totalWidth - (((position - currentPageStart) / mRow) * columnWidth);
            }

            final int childStart = helper.getDecoratedStart(targetView);
            return childStart - distance;
        } else {
            int totalHeight = mRecyclerView.getHeight();

            int rowHeight = totalHeight / mRow;

            int position = layoutManager.getPosition(targetView);
            int pageIndex = pageIndex(position);

            int currentPageStart = pageIndex * countOfPage();

            int distance = ((position - currentPageStart) / mColumn) * rowHeight;

            final int childStart = helper.getDecoratedStart(targetView);
            return childStart - distance;
        }
    }

    @Nullable
    @Override
    public View findSnapView(RecyclerView.LayoutManager layoutManager) {
        if (layoutManager.canScrollVertically()) {
            return findCenterView(layoutManager, getVerticalHelper(layoutManager));
        }
        if (layoutManager.canScrollHorizontally()) {
            return findCenterView(layoutManager, getHorizontalHelper(layoutManager));
        }
        return null;
    }

    /**
     * get the page of position
     */
    private int pageIndex(int position) {
        return position / countOfPage();
    }

    /**
     * the total count of per page
     */
    private int countOfPage() {
        return mRow * mColumn;
    }

    /**
     * Return the child view that is currently closest to the center of this parent.
     */
    @Nullable
    private View findCenterView(RecyclerView.LayoutManager layoutManager,
                                OrientationHelper helper) {
        int childCount = layoutManager.getChildCount();
        if (childCount == 0) {
            return null;
        }

        View closestChild = null;
        final int center;
        if (layoutManager.getClipToPadding()) {
            center = helper.getStartAfterPadding() + helper.getTotalSpace() / 2;
        } else {
            center = helper.getEnd() / 2;
        }
        int absClosest = Integer.MAX_VALUE;

        for (int i = 0; i < childCount; i++) {
            final View child = layoutManager.getChildAt(i);
            int childCenter = helper.getDecoratedCenter(child);
            int absDistance = Math.abs(childCenter - center);

            // Set the center child as closest if previous too far
            if (absDistance < absClosest) {
                absClosest = absDistance;
                closestChild = child;
            }
        }

        return closestChild;
    }

    @Override
    public int findTargetSnapPosition(RecyclerView.LayoutManager layoutManager, int velocityX,
                                      int velocityY) {
        final int itemCount = layoutManager.getItemCount();
        if (itemCount == 0) {
            return RecyclerView.NO_POSITION;
        }

        View mStartMostChildView = null;
        if (layoutManager.canScrollVertically()) {
            mStartMostChildView = findStartView(layoutManager, getVerticalHelper(layoutManager));
        }
        if (layoutManager.canScrollHorizontally()) {
            mStartMostChildView = findStartView(layoutManager, getHorizontalHelper(layoutManager));
        }

        if (mStartMostChildView == null) {
            return RecyclerView.NO_POSITION;
        }
        final int centerPosition = layoutManager.getPosition(mStartMostChildView);
        if (centerPosition == RecyclerView.NO_POSITION) {
            return RecyclerView.NO_POSITION;
        }

        final boolean forwardDirection;
        if (layoutManager.canScrollHorizontally()) {
            forwardDirection = velocityX > 0;
        } else {
            forwardDirection = velocityY > 0;
        }
        boolean reverseLayout = false;
        if ((layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider)) {
            RecyclerView.SmoothScroller.ScrollVectorProvider vectorProvider =
                    (RecyclerView.SmoothScroller.ScrollVectorProvider) layoutManager;
            PointF vectorForEnd = vectorProvider.computeScrollVectorForPosition(itemCount - 1);
            if (vectorForEnd != null) {
                reverseLayout = vectorForEnd.x < 0 || vectorForEnd.y < 0;
            }
        }

        int pageIndex = pageIndex(centerPosition);

        int currentPageStart = pageIndex * countOfPage();

        return reverseLayout
                ? (forwardDirection ? (currentPageStart - countOfPage()) : currentPageStart)
                : (forwardDirection ? (currentPageStart + countOfPage()) : (currentPageStart + countOfPage() - 1));
    }

    @Nullable
    private View findStartView(RecyclerView.LayoutManager layoutManager,
                               OrientationHelper helper) {
        int childCount = layoutManager.getChildCount();
        if (childCount == 0) {
            return null;
        }

        View closestChild = null;
        int startest = Integer.MAX_VALUE;

        for (int i = 0; i < childCount; i++) {
            final View child = layoutManager.getChildAt(i);
            int childStart = helper.getDecoratedStart(child);

            // Set child start closest if previous too far
            if (childStart < startest) {
                startest = childStart;
                closestChild = child;
            }
        }

        return closestChild;
    }

    @Override
    protected LinearSmoothScroller createSnapScroller(final RecyclerView.LayoutManager layoutManager) {
        if (!(layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider)) {
            return null;
        }
        return new LinearSmoothScroller(mRecyclerView.getContext()) {
            @Override
            protected void onTargetFound(View targetView, RecyclerView.State state, Action action) {
                int[] snapDistances = calculateDistanceToFinalSnap(mRecyclerView.getLayoutManager(),
                        targetView);
                final int dx = snapDistances[0];
                final int dy = snapDistances[1];
                final int time = calculateTimeForDeceleration(Math.max(Math.abs(dx), Math.abs(dy)));
                if (time > 0) {
                    action.update(dx, dy, time, mDecelerateInterpolator);
                }
            }

            @Override
            protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
                return MILLISECONDS_PER_INCH / displayMetrics.densityDpi;
            }

            @Override
            protected int calculateTimeForScrolling(int dx) {
                return Math.min(MAX_SCROLL_ON_FLING_DURATION, super.calculateTimeForScrolling(dx));
            }

            @Override
            public PointF computeScrollVectorForPosition(int targetPosition) {
                return null;
            }
        };
    }

    @NonNull
    private OrientationHelper getVerticalHelper(@NonNull RecyclerView.LayoutManager layoutManager) {
        if (mVerticalHelper == null || mVerticalHelper.getLayoutManager() != layoutManager) {
            mVerticalHelper = OrientationHelper.createVerticalHelper(layoutManager, mIsLeftToRight);
        }
        return mVerticalHelper;
    }

    @NonNull
    private OrientationHelper getHorizontalHelper(@NonNull RecyclerView.LayoutManager layoutManager) {
        if (mHorizontalHelper == null || mHorizontalHelper.getLayoutManager() != layoutManager) {
            mHorizontalHelper = OrientationHelper.createHorizontalHelper(layoutManager, mIsLeftToRight);
        }
        return mHorizontalHelper;
    }
}

/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */

public abstract class OrientationHelper {

    final RecyclerView.LayoutManager mLayoutManager;
    final boolean mIsLeftToRight;

    private OrientationHelper(RecyclerView.LayoutManager layoutManager, boolean isLeftToRight) {
        mLayoutManager = layoutManager;
        mIsLeftToRight = isLeftToRight;
    }

    public RecyclerView.LayoutManager getLayoutManager() {
        return mLayoutManager;
    }

    /**
     * Returns the start of the view including its decoration and margin.
     */
    public abstract int getDecoratedStart(View view);

    /**
     * Returns the center of the view considering its decoration and margin.
     */
    public abstract int getDecoratedCenter(View view);

    /**
     * Returns the space occupied by this View in the current orientation including decorations and
     * margins.
     */
    public abstract int getDecoratedMeasurement(View view);

    /**
     * Returns the start position of the layout after the start padding is added.
     */
    public abstract int getStartAfterPadding();

    /**
     * Returns the end position of the layout without taking padding into account.
     */
    public abstract int getEnd();

    /**
     * Returns the total space to layout.
     */
    public abstract int getTotalSpace();

    public static OrientationHelper createHorizontalHelper(
            RecyclerView.LayoutManager layoutManager, boolean isLeftToRight) {
        return new OrientationHelper(layoutManager, isLeftToRight) {

            @Override
            public int getEnd() {
                return mLayoutManager.getWidth();
            }

            @Override
            public int getStartAfterPadding() {
                return mLayoutManager.getPaddingStart();
            }

            @Override
            public int getDecoratedMeasurement(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedMeasuredWidth(view) + params.leftMargin
                        + params.rightMargin;
            }

            @Override
            public int getDecoratedStart(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                if (mIsLeftToRight) {
                    return mLayoutManager.getDecoratedLeft(view) - params.leftMargin;
                } else {
                    return mLayoutManager.getDecoratedRight(view) + params.rightMargin;
                }
            }

            @Override
            public int getDecoratedCenter(View view) {
                int left = mLayoutManager.getDecoratedLeft(view);
                int right = mLayoutManager.getDecoratedRight(view);
                return left + (right - left) / 2;
            }

            @Override
            public int getTotalSpace() {
                return mLayoutManager.getWidth() - mLayoutManager.getPaddingLeft()
                        - mLayoutManager.getPaddingRight();
            }
        };
    }

    public static OrientationHelper createVerticalHelper(
            RecyclerView.LayoutManager layoutManager, boolean isLeftToRight) {
        return new OrientationHelper(layoutManager, isLeftToRight) {

            @Override
            public int getEnd() {
                return mLayoutManager.getHeight();
            }

            @Override
            public int getStartAfterPadding() {
                return mLayoutManager.getPaddingTop();
            }

            @Override
            public int getDecoratedMeasurement(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedMeasuredHeight(view) + params.topMargin
                        + params.bottomMargin;
            }

            @Override
            public int getDecoratedStart(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedTop(view) - params.topMargin;
            }

            @Override
            public int getDecoratedCenter(View view) {
                int top = mLayoutManager.getDecoratedTop(view);
                int bottom = mLayoutManager.getDecoratedBottom(view);
                return top + (bottom - top) / 2;
            }


            @Override
            public int getTotalSpace() {
                return mLayoutManager.getHeight() - mLayoutManager.getPaddingTop()
                        - mLayoutManager.getPaddingBottom();
            }
        };
    }
}
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages;

import android.content.Context;
import android.graphics.Rect;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

import static android.view.View.LAYOUT_DIRECTION_RTL;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

class ShiftedLastRowLayoutManager extends LinearLayoutManager {

    public static final String TAG = ShiftedLastRowLayoutManager.class.getSimpleName();

    private final int mColumnCount;
    private final int mHorizontalSpaceBetweenItems;
    private final boolean mShiftLastRow;
    private int mWidth = 0;

    //Required for content to be centered horizontally
    private int mRecyclerViewPaddingHorizontal = 0;

    ShiftedLastRowLayoutManager(Context context,
                                @SuppressWarnings("SameParameterValue") int columnCount,
                                int horizontalSpaceBetweenItems, boolean shiftLastRow) {
        super(context);
        mColumnCount = columnCount;
        mHorizontalSpaceBetweenItems = horizontalSpaceBetweenItems;
        mShiftLastRow = shiftLastRow;
    }

    int getSpanCount() {
        return mColumnCount;
    }

    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        String logString = String.format(Locale.US, "onLayoutChildren(%s, %s)", recycler, state);
        GLog.d(TAG, logString);

        detachAndScrapAttachedViews(recycler);
        layoutChildren(recycler, state);
    }

    private void layoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        String logString = String.format(Locale.US, "layoutChildren(%s, %s)", recycler, state);
        GLog.d(TAG, logString);

        int count = state.getItemCount();

        boolean parentWidthCalculated = false;
        for (int i = 0; i < count; i++) {
            View itemView = recycler.getViewForPosition(i);
            addView(itemView, i);
            measureChildWithMargins(itemView, 0, 0);

            int itemDecoratedMeasuredWidth = getDecoratedMeasuredWidth(itemView);
            int itemDecoratedMeasuredHeight = getDecoratedMeasuredHeight(itemView);

            if (!parentWidthCalculated) {
                calculateParentWidth(itemDecoratedMeasuredWidth);
                calculateRecyclerViewPadding(itemView);
                parentWidthCalculated = true;
            }

            int marginStart = getItemMarginStart(i, count, itemDecoratedMeasuredWidth);
            marginStart += mRecyclerViewPaddingHorizontal;
            int top = getItemTop(i, itemView);

            int left = marginStart;
            int right = marginStart + itemDecoratedMeasuredWidth;
            if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) {
                right = getWidth() - marginStart;
                left = right - itemDecoratedMeasuredWidth;
            }

            layoutDecorated(itemView, left, top, right, top + itemDecoratedMeasuredHeight);
        }
    }

    /**
     * Calculates the padding required to be added on the left and on the right
     * in order to make RecyclerView content be centered on the screen
     */
    private void calculateRecyclerViewPadding(final View itemView) {
        String logString = String.format(Locale.US, "calculateRecyclerViewPadding(%s)", itemView);
        GLog.d(TAG, logString);

        mRecyclerViewPaddingHorizontal = (getWidth() - mWidth) / 2;
    }

    private int getItemMarginStart(int position, int count, int itemWidth) {
        String logString = String.format(Locale.US, "getItemLeft(%d, %d, %d)",
                position, count, itemWidth);
        GLog.d(TAG, logString);

        int marginStart = isFirstColumn(position) ? getPaddingStart() :
                ((getItemWidthWithHorizontalSpace(itemWidth)) * (position % mColumnCount));

        if (mShiftLastRow) {
            if (isNotFirstRow(position) && isLastRowNotFull(count) && isItemInLastRow(position)) {
                marginStart = marginStart + (getItemWidthWithHorizontalSpace(itemWidth)) / 2;
            }
        }
        return marginStart;
    }

    private boolean isFirstColumn(int position) {
        boolean result = position % mColumnCount == 0;

        String logString = String.format(Locale.US, "isFirstColumn(%d) => %b",
                position, result);
        GLog.d(TAG, logString);

        return result;
    }

    private int getItemWidthWithHorizontalSpace(int itemWidth) {
        int result = itemWidth + mHorizontalSpaceBetweenItems;

        String logString = String.format(Locale.US, "getItemWidthWithHorizontalSpace(%d) => %d",
                itemWidth, result);
        GLog.d(TAG, logString);

        return result;
    }

    private boolean isNotFirstRow(int position) {
        boolean result = position >= mColumnCount;

        String logString = String.format(Locale.US, "isNotFirstRow(%d) => %b",
                position, result);
        GLog.d(TAG, logString);

        return result;
    }

    private boolean isLastRowNotFull(int count) {
        boolean result = count % mColumnCount != 0;

        String logString = String.format(Locale.US, "isLastRowNotFull(%d) => %b",
                count, result);
        GLog.d(TAG, logString);

        return result;
    }

    private boolean isItemInLastRow(int position) {
        boolean result = position >= (position / mColumnCount + 1) * mColumnCount - mColumnCount;

        String logString = String.format(Locale.US, "isItemInLastRow(%d) => %b",
                position, result);
        GLog.d(TAG, logString);

        return result;
    }

    private int getItemTop(int position, View itemView) {
        int result = getPaddingTop() + (position / mColumnCount) * itemView.getMeasuredHeight();

        String logString = String.format(Locale.US, "getItemTop(%d, %s) => %d",
                position, itemView, result);
        GLog.d(TAG, logString);

        return result;
    }

    private void calculateParentWidth(int itemWidth) {
        mWidth = getItemWidthWithHorizontalSpace(itemWidth) * 3 - mHorizontalSpaceBetweenItems;

        String logString = String.format(Locale.US, "calculateParentWidth(%d) => %d",
                itemWidth, mWidth);
        GLog.d(TAG, logString);
    }

    @Override
    public RecyclerView.LayoutParams generateDefaultLayoutParams() {
        GLog.d(TAG, "generateDefaultLayoutParams()");
        return new RecyclerView.LayoutParams(RecyclerView.LayoutParams.WRAP_CONTENT,
                RecyclerView.LayoutParams.WRAP_CONTENT);
    }

    @Override
    public void setMeasuredDimension(Rect childrenBounds, int wSpec, int hSpec) {
        String logString = String.format(Locale.US, "setMeasuredDimension(%s, %d, %d)",
                childrenBounds, wSpec, hSpec);
        GLog.d(TAG, logString);

        int height = getMeasuredHeight(childrenBounds, hSpec);
        int width = getMeasuredWidth(wSpec);
        setMeasuredDimension(width, height);
    }

    private int getMeasuredHeight(Rect childrenBounds, int hSpec) {
        int verticalPadding = getPaddingTop() + getPaddingBottom();
        int usedHeight = childrenBounds.height() + verticalPadding;
        int result = chooseSize(hSpec, usedHeight, getMinimumHeight());

        String logString = String.format(Locale.US, "getMeasuredHeight(%s, %d) => %d",
                childrenBounds, hSpec, result);
        GLog.d(TAG, logString);

        return result;
    }

    private int getMeasuredWidth(int wSpec) {
        int horizontalPadding = getPaddingLeft() + getPaddingRight();
        int usedWidth = mWidth + horizontalPadding;
        int result = chooseSize(wSpec, usedWidth, getMinimumWidth());

        String logString = String.format(Locale.US, "getMeasuredWidth(%d) => %d",
                wSpec, result);
        GLog.d(TAG, logString);

        return result;
    }

    @Override
    public boolean isAutoMeasureEnabled() {
        return true;
    }

    @Override
    public boolean canScrollHorizontally() {
        return false;
    }

    @Override
    public boolean canScrollVertically() {
        return false;
    }
}
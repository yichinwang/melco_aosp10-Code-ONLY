/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.utils;

import android.content.Context;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.AttributeSet;
import android.view.View;

import com.mitsubishielectric.ahu.lib.commonappdrawer.fragments.IDisableScrollLayoutManager;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

public class AppsGridLayoutManager extends GridLayoutManager implements IDisableScrollLayoutManager {
    private boolean mIsCanScrollVertically = true;

    public AppsGridLayoutManager(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public AppsGridLayoutManager(Context context, int spanCount) {
        super(context, spanCount);
    }

    public AppsGridLayoutManager(Context context, int spanCount, int orientation, boolean reverseLayout) {
        super(context, spanCount, orientation, reverseLayout);
    }

    @Override
    public boolean canScrollVertically() {
        return mIsCanScrollVertically;
    }

    @Override
    public void enableScroll(boolean isEnableScroll) {
        mIsCanScrollVertically = isEnableScroll;
    }

    @Override
    public int computeVerticalScrollOffset(RecyclerView.State state) {
        if (getChildCount() == 0) {
            return 0;
        }
        final View childFirst = getChildAt(0);
        final int itemHeight = getDecoratedMeasuredHeight(childFirst);
        final int firstVisiblePosition = findFirstVisibleItemPosition();
        int rowsBefore = firstVisiblePosition / getSpanCount();

        final View firstVisibleChild = findViewByPosition(firstVisiblePosition);
        int result = itemHeight - getDecoratedBottom(firstVisibleChild);
        if (result == 0 && firstVisiblePosition % getSpanCount() != 0) {
            rowsBefore++;
        }
        result += rowsBefore * itemHeight;
        return result;
    }

    @Override
    public int computeVerticalScrollRange(RecyclerView.State state) {
        if (getChildCount() == 0) {
            return 0;
        }
        final View firstChild = getChildAt(0);
        final int itemHeight = getDecoratedMeasuredHeight(firstChild);
        final int bottomDecorationHeight = getBottomDecorationHeight(firstChild);
        final int itemCount = state.getItemCount();

        int rowsCount = itemCount / getSpanCount();
        if (itemCount % getSpanCount() != 0) {
            rowsCount++;
        }
        return rowsCount * itemHeight - bottomDecorationHeight;
    }

    @Override
    public int computeVerticalScrollExtent(RecyclerView.State state) {
        return getHeight();
    }
}

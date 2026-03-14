/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
    private final static String TAG = GridSpacingItemDecoration.class.getSimpleName();
    private final int mSpanCount;
    private final ItemDecorationSpaces mItemDecorationSpaces;
    private String mDisplayType;

    public GridSpacingItemDecoration(int spanCount, @NonNull ItemDecorationSpaces spaces,
                                     @NonNull String displayType) {
        if (spanCount < 1) {
            throw new IllegalArgumentException("Span count should be at least 1. Provided "
                    + spanCount);
        }

        mSpanCount = spanCount;
        mItemDecorationSpaces = spaces;
        mDisplayType = displayType;
        GLog.d(TAG, "mSpanCount=" + mSpanCount
                + ",mItemDecorationSpaces=" + mItemDecorationSpaces
                + ",mDisplayType=" + mDisplayType);
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        final int position = parent.getChildAdapterPosition(view); // item position
        final int column = position % mSpanCount; // item column

        final int columnSpace = mItemDecorationSpaces.columnSpace;
        final int rowSpace = mItemDecorationSpaces.rowSpace;
        final LinearLayoutManager layoutManager = (LinearLayoutManager) parent.getLayoutManager();
        final boolean isVertical = layoutManager.getOrientation() == GridLayoutManager.VERTICAL;


        if (isVertical) {
            outRect.left = column * columnSpace / mSpanCount;
            outRect.right = columnSpace - (column + 1) * columnSpace / mSpanCount;

            if (position >= mSpanCount) {
                outRect.top = rowSpace; // item top
            }
        } else {
            outRect.left = columnSpace / 2;
            outRect.right = columnSpace / 2;
            outRect.top = column * columnSpace / mSpanCount;
        }
    }

    public static final class ItemDecorationSpaces {
        private final int columnSpace;
        private final int rowSpace;

        public ItemDecorationSpaces(int columnSpace, int rowSpace) {
            this.columnSpace = columnSpace;
            this.rowSpace = rowSpace;
        }
    }
}

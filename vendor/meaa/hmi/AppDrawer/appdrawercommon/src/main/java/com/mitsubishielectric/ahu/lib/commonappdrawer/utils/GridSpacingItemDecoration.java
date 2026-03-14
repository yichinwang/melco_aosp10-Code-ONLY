/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.utils;

import android.graphics.Rect;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;

import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 *
 * DividerItemDecoration is a {@link RecyclerView.ItemDecoration} that adds a space
 * between items of a {@link androidx.recyclerview.widget.GridLayoutManager}.
 */
public final class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
    private static final int UNDEFINED_PADDING = Integer.MIN_VALUE;

    private final int mColumnCount;
    private final int mMarginEnd;
    private final int mMarginBottom;
    private boolean mIsPaddingDefined = false;
    private int mPaddingEnd = UNDEFINED_PADDING;
    private int mPaddingBottom = UNDEFINED_PADDING;

    public GridSpacingItemDecoration(int marginEnd, int marginBottom, int columnCount) {
        this(marginEnd, marginBottom, UNDEFINED_PADDING, UNDEFINED_PADDING, columnCount);
    }

    public GridSpacingItemDecoration(int marginEnd, int marginBottom, int paddingEnd,
            int paddingBottom, int columnCount) {
        mMarginEnd = marginEnd;
        mMarginBottom = marginBottom;
        mColumnCount = columnCount;
        mPaddingEnd = paddingEnd;
        mPaddingBottom = paddingBottom;
        mIsPaddingDefined = (paddingEnd != UNDEFINED_PADDING) &&
                (paddingBottom != UNDEFINED_PADDING);
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        final int itemCount = parent.getLayoutManager().getItemCount();
        final int itemPosition = parent.getChildAdapterPosition(view);
        final int column = itemPosition % mColumnCount;

        final int startMargin = column * mMarginEnd / mColumnCount;
        final int endMargin = mMarginEnd - (column + 1) * mMarginEnd / mColumnCount;

        if (Utils.isLocaleRtL()) {
            outRect.left = endMargin;
            outRect.right = startMargin;
        } else {
            outRect.left = startMargin;
            outRect.right = endMargin;
        }

        if (!isLastRow(itemCount, mColumnCount, itemPosition)) {
            outRect.bottom = mMarginBottom;
        }

        if (mIsPaddingDefined) {
            final int updatedPaddingBottom = isLastRow(itemCount, mColumnCount, itemPosition) ? 0 :
                    mPaddingBottom;
            // in order for the elements to have the same width we need to calculate both padding
            // start and padding end
            final int updatedPaddingStart = column * mPaddingEnd / mColumnCount;
            final int updatedPaddingEnd = mPaddingEnd - (column + 1) * mPaddingEnd / mColumnCount;
            if (Utils.isLocaleRtL()) {
                view.setPadding(updatedPaddingEnd, 0, updatedPaddingStart, updatedPaddingBottom);
            } else {
                view.setPadding(updatedPaddingStart, 0, updatedPaddingEnd, updatedPaddingBottom);
            }
        }
    }

    private static boolean isLastRow(int itemCount, int columnCount, int itemPosition) {
        final int lastColumnStartIndex = (int)Math.ceil(itemCount / ((double)columnCount) - 1) * columnCount;
        return itemPosition >= lastColumnStartIndex;
    }
}

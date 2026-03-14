/**
 * @file       ItemOffsetDecoration.java.
 * @brief      This file contains methods to be used in {@link RadioPopupPresetPlayingFragment}
 *             with {@link RadioPopupPresetPlayingAdapter} for setting up space/offset around views
 *             in GridLayoutManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.decorator;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;



/**
 * @brief Implementation of ItemOffsetDecoration class.
 */
public class ItemOffsetDecoration extends RecyclerView.ItemDecoration {

    /**
     * Variable to store default item view left boundary limit.
     */
    private static final int DEFAULT_LEFT_OFFSET = 0;
    /**
     * Variable to store default item view right boundary limit.
     */
    private static final int DEFAULT_RIGHT_OFFSET = 0;
    /**
     * Variable to store default item view top boundary limit.
     */
    private static final int DEFAULT_TOP_OFFSET = 0;
    /**
     * Variable to store default item view bottom boundary limit.
     */
    private static final int DEFAULT_BOTTOM_OFFSET = 0;

    /**
     * Variable to store offset/gap across tiles.
     */
    private int mItemOffset;

    /**
     * Variable to store number of column.
     */
    private int mSpanCount;

    /**
     * @brief ItemOffsetDecoration constructor.
     * @param itemOffset : offset value.
     */
    public ItemOffsetDecoration(int itemOffset, int spanCount) {
        mItemOffset = itemOffset;
        mSpanCount = spanCount;
    }

    /**
     * @brief Method to get offset for item views(child)
     *        and modifying all bounds- top, bottom, left and right for equal spacing.
     * @param outRect : Rect, the number of pixels in which a view should be inserted.
     * @param view : Views (child) which to be modified or decorated.
     * @param parent : Corresponding recycler view where decorations being applied.
     * @param state : Recycler view State state, contains focus, scroll etc info.
     */
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        int position = parent.getChildAdapterPosition(view); // item position
        // column count fixed = 5

        if (position >= 0) {
            int column = position % mSpanCount; // item column

            outRect.left = mItemOffset - column * mItemOffset / mSpanCount;
            outRect.right = (column + 1) * mItemOffset / mSpanCount;

            if (position < mSpanCount) { // top edge
                outRect.top = mItemOffset;
            }
            outRect.bottom = mItemOffset; // item bottom
        } else {
            outRect.left = DEFAULT_LEFT_OFFSET;
            outRect.right = DEFAULT_RIGHT_OFFSET;
            outRect.top = DEFAULT_TOP_OFFSET;
            outRect.bottom = DEFAULT_BOTTOM_OFFSET;
        }
    }
}
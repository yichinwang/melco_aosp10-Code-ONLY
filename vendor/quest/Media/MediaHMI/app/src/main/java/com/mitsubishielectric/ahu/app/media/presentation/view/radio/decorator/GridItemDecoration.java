/**
 * @file       GridItemDecoration.java
 * @brief      This class used to display the spacing between the recycler view list item
 *             in a grid view layout manager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jijith J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.decorator;

import android.graphics.Rect;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;


/**
 * Item decorator class to display the recycler list as grid with appropriate margins.
 */
public class GridItemDecoration extends RecyclerView.ItemDecoration {

    /**
     * Variable for the span count.
     */
    private int mSpanCount;

    /**
     * Variable for the vertical spacing.
     */
    private int mVerticalSpacing;

    /**
     * Variable for horizontal spacing.
     */
    private int mHorizontalSpacing;

    /**
     * Variable for edge.
     */
    private boolean mHasEdge;

    /**
     * Instance to store current language is RTL or not
     */
    private boolean mIsRightToLeft;

    /**
     * @brief Constructor to initialize the GridItemDecoration.
     *
     * @param spanCount : count of the list item in each row.
     * @param verticalSpacing : Vertical spacing of the list item.
     * @param horizontalSpacing : Horizontal spacing of the list item.
     * @param hasEdge : Edge of the recycler view is included or not.
     */
    public GridItemDecoration(int spanCount, int verticalSpacing, int horizontalSpacing, boolean hasEdge) {
        this.mSpanCount = spanCount;
        this.mVerticalSpacing = verticalSpacing;
        this.mHorizontalSpacing = horizontalSpacing;
        this.mHasEdge = hasEdge;
        mIsRightToLeft = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault())
                == ViewCompat.LAYOUT_DIRECTION_RTL;
    }

    /**
     * @brief Retrieve any offsets for the given item. Each field of <code>outRect</code> specifies
     *        the number of pixels that the item view should be inset by, similar to padding or margin.
     *        The default implementation sets the bounds of outRect to 0 and returns.
     *
     * @param outRect : Rect to receive the output.
     * @param view : The child view to decorate
     * @param parent : RecyclerView this ItemDecoration is decorating
     * @param state : The current state of RecyclerView.
     */
    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, RecyclerView parent,
                               @NonNull RecyclerView.State state) {
        int position = parent.getChildAdapterPosition(view);
        int column = position % mSpanCount;

        if (mHasEdge) {
            outRect.left = mVerticalSpacing - column * mVerticalSpacing / mSpanCount;
            outRect.right = (column + 1) * mVerticalSpacing / mSpanCount;

            if (position < mSpanCount) {
                outRect.top = mVerticalSpacing;
            }
            outRect.bottom = mVerticalSpacing;
        } else {
            if (mIsRightToLeft) {
                outRect.right = column * mVerticalSpacing / mSpanCount;
                outRect.left = mVerticalSpacing - (column + 1) * mVerticalSpacing / mSpanCount;
            } else {
                outRect.left = column * mVerticalSpacing / mSpanCount;
                outRect.right = mVerticalSpacing - (column + 1) * mVerticalSpacing / mSpanCount;
            }
            if (position >= mSpanCount) {
                outRect.top = mHorizontalSpacing;
            }
        }
    }
}

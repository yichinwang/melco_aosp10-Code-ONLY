/**
 * @file       VehicleControlsShortcutGridItemDecoration.java
 * @brief      VehicleControlsShortcutGridItemDecoration to add space between grid items.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Swarna
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * @brief Class to provide custom ItemDecoration to recyclerview
 */
public class VehicleControlsShortcutGridItemDecoration extends RecyclerView.ItemDecoration {

    /**
     * Space to be added between items
     */
    private int mSpanCount;
    private int mSpacing;
    private boolean mIncludeEdge;

    /**
     * @brief Constructor method
     */
    public VehicleControlsShortcutGridItemDecoration(int spanCount, int spacing, boolean includeEdge) {
        this.mSpanCount = spanCount;
        this.mSpacing = spacing;
        this.mIncludeEdge = includeEdge;
    }

    /**
     * @brief Method to set the bounds
     * @param outRect view bounds
     * @param view item view for RecyclerView
     * @param parent instance of RecyclerView
     * @param state current RecyclerView state
     */
    @Override
    public void getItemOffsets(Rect outRect, View view,
                               RecyclerView parent, RecyclerView.State state) {
        int position = parent.getChildAdapterPosition(view); // item position
        int column = position % mSpanCount; // item column

        if (mIncludeEdge) {
            outRect.left = mSpacing - column * mSpacing / mSpanCount;
            outRect.right = (column + 1) * mSpacing / mSpanCount;

            if (position < mSpanCount) { // top edge
                outRect.top = mSpacing;
            }
            outRect.bottom = mSpacing; // item bottom
        } else {
            outRect.left = column * mSpacing / mSpanCount;
            outRect.right = mSpacing - (column + 1) * mSpacing / mSpanCount;
            if (position >= mSpanCount) {
                outRect.top = mSpacing; // item top
            }
        }
    }
}
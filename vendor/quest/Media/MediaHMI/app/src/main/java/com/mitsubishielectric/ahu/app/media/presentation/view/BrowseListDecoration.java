/**
 * @file        BrowseListDecoration.java
 * @brief       This file is used add divider between RecyclerView items.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * @brief  Class used add divider between RecyclerView items.
 */
public class BrowseListDecoration extends RecyclerView.ItemDecoration {

    /**
     * Variable to store divider height.
     */
    private final int mVerticalSpaceHeight;

    /**
     * @brief Class constructor
     * @param: verticalSpaceHeight
     */
    public BrowseListDecoration(int verticalSpaceHeight) {
        this.mVerticalSpaceHeight = verticalSpaceHeight;
    }

    /**
     * @brief Retrieve any offsets for the given item.
     * @param: outRect Rect to receive the output.
     * @param: view    The child view to decorate
     * @param: parent  RecyclerView this ItemDecoration is decorating
     * @param: state   The current state of RecyclerView.
     */
    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent,
                               @NonNull RecyclerView.State state) {
        if (view.getTag() == null || (view.getTag() != null
                && (int) view.getTag() != 0)) {
            outRect.top = mVerticalSpaceHeight;
        }
    }
}

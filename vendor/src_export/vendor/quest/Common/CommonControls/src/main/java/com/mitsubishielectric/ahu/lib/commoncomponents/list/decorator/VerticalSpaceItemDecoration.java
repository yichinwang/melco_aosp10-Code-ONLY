/**
 * @file        VerticalSpaceItemDecoration.java
 * @brief       This file is used add divider between RecyclerView items.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suvindas E
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.list.decorator;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * @brief  Class used add divider between RecyclerView items.
 */
public class VerticalSpaceItemDecoration extends RecyclerView.ItemDecoration {
    /**
     * Variable to store divider height.
     */
    private final int mVerticalSpaceHeight;

    /**
     * @brief Class constructor
     * @param: verticalSpaceHeight
     */
    public VerticalSpaceItemDecoration(int verticalSpaceHeight) {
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
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                               RecyclerView.State state) {
        outRect.bottom = mVerticalSpaceHeight;
    }
}
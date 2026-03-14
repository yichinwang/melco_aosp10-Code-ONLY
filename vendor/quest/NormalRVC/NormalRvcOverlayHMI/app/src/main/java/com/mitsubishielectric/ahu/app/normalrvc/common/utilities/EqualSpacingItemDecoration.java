/**
 * @file        EqualSpacingItemDecoration.java
 * @brief       This file contains the EqualSpacingItemDecoration used for normal rvc overlay hmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen John
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TAG;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief EqualSpacingItemDecoration object.
 */
public class EqualSpacingItemDecoration extends RecyclerView.ItemDecoration {

    /**
     * variable for EqualSpacingItemDecoration horizontal.
     */
    public static final int HORIZONTAL = 0;
    /**
     * Variable for EqualSpacingItemDecoration vertical.
     */
    public static final int VERTICAL = 1;
    /**
     * Variable for EqualSpacingItemDecoration Grid.
     */
    public static final int GRID = 2;
    /**
     * Variable for mSpacing.
     */
    private final int mSpacing;
    /**
     * Variable for mDisplayMode.
     */
    private int mDisplayMode;


    /**
     * @brief Constructor
     * @param spacing : spacing
     */
    public EqualSpacingItemDecoration(int spacing) {
        this(spacing, -1);
    }


    /**
     * @brief Constructor
     * @param spacing : spacing
     * @param displayMode : display mode
     */
    public EqualSpacingItemDecoration(int spacing, int displayMode) {
        mSpacing = spacing;
        mDisplayMode = displayMode;
    }

    /**
     * @brief Method to get item off set
     * @param outRect : out rect
     * @param view : view
     * @param parent : parent
     * @param state :state
     */
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        int position = parent.getChildViewHolder(view).getAdapterPosition();
        int itemCount = state.getItemCount();
        RecyclerView.LayoutManager layoutManager = parent.getLayoutManager();
        setSpacingForDirection(outRect, layoutManager, position, itemCount);
    }

    /**
     * @brief Method to set spacing
     * @param outRect : out rect
     * @param layoutManager : layout manager
     * @param position : position
     * @param itemCount : item count
     */
    private void setSpacingForDirection(Rect outRect,
                                        RecyclerView.LayoutManager layoutManager,
                                        int position,
                                        int itemCount) {

        if (mDisplayMode == -1) {
            mDisplayMode = resolveDisplayMode(layoutManager);
        }

        switch (mDisplayMode) {
            case HORIZONTAL:
                outRect.left = mSpacing;
                outRect.right = position == itemCount - 1 ? mSpacing : 0;
                outRect.top = mSpacing;
                outRect.bottom = mSpacing;
                break;
            case VERTICAL:
                outRect.left = mSpacing;
                outRect.right = mSpacing;
                outRect.top = mSpacing;
                outRect.bottom = position == itemCount - 1 ? mSpacing : 0;
                break;
            case GRID:
                if (layoutManager instanceof GridLayoutManager) {
                    GridLayoutManager gridLayoutManager = (GridLayoutManager) layoutManager;
                    int cols = gridLayoutManager.getSpanCount();


                    outRect.left = mSpacing;
                    outRect.right = position % cols == cols - 1 ? mSpacing : 0;
                    outRect.top = mSpacing;
                    int rows = itemCount / cols;
                    outRect.bottom = position / cols == rows - 1 ? mSpacing : 0;
                }
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "setSpacingForDirection : default");
                break;
        }
    }

    /**
     * @brief Method to resolve display mode
     * @param layoutManager : layout manager
     * @return RecyclerView.LayoutManager : layout manager
     */
    private int resolveDisplayMode(RecyclerView.LayoutManager layoutManager) {
        int displayMode;
        if (layoutManager instanceof GridLayoutManager) {
            displayMode = GRID;
        } else if (layoutManager.canScrollHorizontally()) {
            displayMode = HORIZONTAL;
        } else {
            displayMode = VERTICAL;
        }
        return displayMode;
    }
}

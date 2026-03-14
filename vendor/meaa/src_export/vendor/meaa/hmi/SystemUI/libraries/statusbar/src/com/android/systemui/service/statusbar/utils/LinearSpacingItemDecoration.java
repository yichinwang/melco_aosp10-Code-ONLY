/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils;

import android.graphics.Rect;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;

/**
 * Created by dmytro.s.morozov@globallogic.com on 06.07.20.
 */
public class LinearSpacingItemDecoration extends RecyclerView.ItemDecoration {

    private int mOrientation;
    private int mSpace;

    public LinearSpacingItemDecoration(@RecyclerView.Orientation int orientation,
                                       int space) {
        mOrientation = orientation;
        mSpace = space;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        final int position = parent.getChildAdapterPosition(view);

        outRect.left = 0;
        outRect.right = 0;
        outRect.top = 0;
        outRect.bottom = 0;

        if (position == 0) {
            return;
        }

        if (mOrientation == RecyclerView.HORIZONTAL) {
            outRect.left = mSpace;
        } else if (mOrientation == RecyclerView.VERTICAL) {
            outRect.top = mSpace;
        }
    }
}

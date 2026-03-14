/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;

import android.content.res.Resources;
import android.graphics.Rect;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;

import com.mitsubishielectric.ahu.launcher.R;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 03.07.20
 */
class ShortcutsItemDecoration extends RecyclerView.ItemDecoration {
    private final int mColumnCount;

    ShortcutsItemDecoration(int columnCount) {
        mColumnCount = columnCount;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                               RecyclerView.State state) {
        int itemPosition = ((RecyclerView.LayoutParams) view.getLayoutParams())
                .getViewAdapterPosition();

        // set the top margin for elements except the horizontal first row
        Resources resources = view.getResources();
        if (itemPosition >= mColumnCount) {
            outRect.top = resources.getDimensionPixelSize(R.dimen.home_manage_shortcut_vertical_space_between_items);
        }
        outRect.left = resources.getDimensionPixelSize(R.dimen.home_manage_shortcut_horizontal_space_between_items);
    }
}

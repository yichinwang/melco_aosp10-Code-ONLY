/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget;


import android.content.Context;
import android.graphics.Rect;
import android.view.View;

import androidx.core.text.TextUtilsCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.launcher.R;

import java.util.Locale;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 14/05/20.
 */
class WidgetListDecorator {
    private final View mView;
    private final boolean mIsScrollVertical;
    private final boolean mIsListScrollable;

    private int mItemWidth;
    private int mItemVerticalSpace;
    private int mItemHorizontalSpace;
    private boolean mIsRtl = TextUtilsCompat.
            getLayoutDirectionFromLocale(Locale.getDefault()) == ViewCompat.LAYOUT_DIRECTION_RTL;


    WidgetListDecorator(View view, boolean isScrollable, boolean isScrollVertical) {
        mView = view;
        mIsListScrollable = isScrollable;
        mIsScrollVertical = isScrollVertical;
        initValues(view.getContext());
    }

    private void initValues(Context context) {
        setListRightMargin(context);
        setItemWidth(context);
        setItemOffset(context);
    }

    private void setListRightMargin(Context context) {
        View recyclerViewRightMargin = mIsScrollVertical ? mView.findViewById(R.id.widget_list_right_margin_space) : null;
        if (recyclerViewRightMargin != null){
            recyclerViewRightMargin.getLayoutParams().width = mIsListScrollable ?
                    context.getResources().getDimensionPixelSize(R.dimen.home_choose_widget_page_list_margin_end) :
                    context.getResources().getDimensionPixelSize(R.dimen.home_choose_widget_page_list_gone_margin_end);
        }
    }

    private void setItemWidth(Context context) {
        mItemWidth = mIsListScrollable && mIsScrollVertical ?
                context.getResources().getDimensionPixelSize(R.dimen.home_choose_widget_page_item_width_with_scroll) :
                context.getResources().getDimensionPixelSize(R.dimen.home_choose_widget_page_item_width);
    }

    private void setItemOffset(Context context) {
        mItemVerticalSpace = context.getResources().
                getDimensionPixelSize(R.dimen.home_choose_widget_page_vertical_space_between_items);
        mItemHorizontalSpace = context.getResources()
                .getDimensionPixelSize(R.dimen.home_choose_widget_page_horizontal_space_between_items);
    }

    int getItemWidth() {
        return mItemWidth;
    }

    int getItemVerticalSpace() {
        return mItemVerticalSpace;
    }

    RecyclerView.ItemDecoration getItemDecoration() {
        return new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
                RecyclerView.LayoutManager layoutManager = parent.getLayoutManager();
                if (layoutManager instanceof GridLayoutManager) {
                    //different LayoutManagers are used
                    if (mIsScrollVertical) {
                        if (mIsRtl) {
                            outRect.right = mItemHorizontalSpace;
                        } else {
                            outRect.left = mItemHorizontalSpace;
                        }
                    } else {
                        outRect.right = mItemHorizontalSpace / 2;
                        outRect.left = mItemHorizontalSpace / 2;
                    }
                    GridLayoutManager gridLayoutManager = (GridLayoutManager) layoutManager;
                    int spanCount = gridLayoutManager.getSpanCount();
                    int itemPosition = parent.getChildAdapterPosition(view);

                    boolean notFirstRow = mIsScrollVertical ?
                            (itemPosition >= spanCount) :
                            (itemPosition % spanCount != 0);

                    if ((mIsScrollVertical && notFirstRow) || (!mIsScrollVertical && notFirstRow)) {
                        outRect.top = mItemVerticalSpace;
                    }
                }
            }
        };
    }
}

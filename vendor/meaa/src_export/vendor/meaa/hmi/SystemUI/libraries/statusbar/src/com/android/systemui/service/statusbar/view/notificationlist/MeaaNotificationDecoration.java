/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.view.notificationlist;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;

import com.android.systemui.R;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class MeaaNotificationDecoration extends DividerItemDecoration {

    private final InsetDrawable mDivider;
    private final int mHeight;

    public MeaaNotificationDecoration(Context context) {
        super(context, VERTICAL);
        Resources resources = context.getResources();

        Drawable dividerDrawable = resources.getDrawable(hmi.common.resources.R.drawable.divider_line_bg);
        mHeight = resources.getDimensionPixelSize(R.dimen.notification_item_divider_height);
        int insetLeft = resources.getDimensionPixelSize(R.dimen.notification_item_divider_margin_left);
        int insetRight = resources.getDimensionPixelSize(R.dimen.notification_item_divider_margin_right);
        mDivider = new InsetDrawable(dividerDrawable, insetLeft, 0, insetRight, 0);
    }

    @Override
    public void onDrawOver(Canvas c, RecyclerView parent, RecyclerView.State state) {
        int left = parent.getPaddingLeft();
        int right = parent.getWidth() - parent.getPaddingRight();

        int childCount = parent.getChildCount();
        for (int i = 0; i < childCount - 1; i++) {
            View child = parent.getChildAt(i);

            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) child.getLayoutParams();

            int top = child.getBottom() + params.bottomMargin;
            int bottom = top + mDivider.getIntrinsicHeight();

            mDivider.setBounds(left, top, right, bottom);
            mDivider.draw(c);
        }
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                               RecyclerView.State state) {
        outRect.bottom = mHeight;
    }

    public int getHeight() {
        return mHeight;
    }
}

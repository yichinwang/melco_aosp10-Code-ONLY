/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.notification.decoration;


import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;
import android.view.View;

import com.android.systemui.R;


/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 18.04.19.
 *
 * This class handle user swipe RIGHT | LEFT
 *
 * Check by listener is swipe available availableSwipe()
 * Notify listener when swipe finish onSwiped()
 *
 */
public class RecyclerItemTouchHelper extends ItemTouchHelper.SimpleCallback {

    private OnSwipedListener mOnSwipedListener;

    public RecyclerItemTouchHelper() {
        super(0, ItemTouchHelper.LEFT);
    }

    @Override
    public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
        return false;
    }

    @Override
    public void onChildDraw(Canvas c, RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        final Drawable background = viewHolder.itemView.getContext().getDrawable(hmi.common.resources.R.drawable.app_bg);
        if (background != null) {
            View itemView = viewHolder.itemView;
            if (dX > 0) {
                background.setBounds(itemView.getLeft(), itemView.getTop(), itemView.getLeft() + (int) dX, itemView.getBottom());
            } else {
                background.setBounds(itemView.getRight() + (int) dX, itemView.getTop(), itemView.getRight(), itemView.getBottom());
            }
            background.draw(c);
        }
    }

    @Override
    public int getSwipeDirs(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
        if (mOnSwipedListener != null && !mOnSwipedListener.availableSwipe(viewHolder)) {
            return 0;
        }
        return super.getSwipeDirs(recyclerView, viewHolder);
    }

    @Override
    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
        if (mOnSwipedListener != null) {
            mOnSwipedListener.onSwiped(viewHolder, direction);
        }
    }

    public void setOnSwipedListener(OnSwipedListener onSwipedListener) {
        this.mOnSwipedListener = onSwipedListener;
    }

    public interface OnSwipedListener {
        void onSwiped(RecyclerView.ViewHolder viewHolder, int direction);
        boolean availableSwipe(RecyclerView.ViewHolder viewHolder);
    }
}

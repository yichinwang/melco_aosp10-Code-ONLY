/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.dragandrop;

import android.view.View;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class DragAndDropLocalState {
    private View mItemView;
    private int mPosition;

    public DragAndDropLocalState(View itemView, int position) {
        mItemView = itemView;
        mPosition = position;
    }

    public View getItemView() {
        return mItemView;
    }

    public void setItemView(View itemView) {
        mItemView = itemView;
    }

    public int getPosition() {
        return mPosition;
    }

    public void setPosition(int position) {
        mPosition = position;
    }
}

/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;

import android.view.View;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public class DragAndDropLocalState {
    private View mView;
    private int mPosition;

    public DragAndDropLocalState(View view, int position) {
        mView = view;
        mPosition = position;
    }

    public View getView() {
        return mView;
    }

    public void setView(View itemView) {
        mView = itemView;
    }

    public int getPosition() {
        return mPosition;
    }

    public void setPosition(int position) {
        mPosition = position;
    }
}

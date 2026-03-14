/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.controller;

/**
 * Created by sergii.muzychuk@globallogic.com on 20.09.21.
 */
enum HorizontalScrollDirection {
    LEFT(-1),
    RIGHT(1);

    private final int mDirection;

    HorizontalScrollDirection(int direction) {
        mDirection = direction;
    }

    public int get() {
        return mDirection;
    }
}

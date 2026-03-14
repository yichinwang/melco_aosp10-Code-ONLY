/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll;

/**
 * Created by Veronika Antonenko (veronika.antonenko@globallogic.com)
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

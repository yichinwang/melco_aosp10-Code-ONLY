/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.verticalscroll;

/**
 * Created by sergii.muzychuk@globallogic.com on 02.07.21.
 */
public enum ScrollDirection {
    UP(-1),
    DOWN(1);

    private final int mDirection;

    ScrollDirection(int direction) {
        mDirection = direction;
    }

    public int get() {
        return mDirection;
    }
}

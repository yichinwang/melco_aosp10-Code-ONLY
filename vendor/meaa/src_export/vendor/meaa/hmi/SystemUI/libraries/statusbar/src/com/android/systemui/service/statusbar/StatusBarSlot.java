/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
final class StatusBarSlot {
    private final int mWidth;
    private final int mHeight;
    private final int mMarginStart;
    private final int mMarginEnd;

    public StatusBarSlot(int width, int height, int marginStart, int marginEnd) {
        mWidth = width;
        mHeight = height;
        mMarginStart = marginStart;
        mMarginEnd = marginEnd;
    }

    public int getWidth() {
        return mWidth;
    }

    public int getHeight() {
        return mHeight;
    }

    public int getMarginStart() {
        return mMarginStart;
    }

    public int getMarginEnd() {
        return mMarginEnd;
    }
}

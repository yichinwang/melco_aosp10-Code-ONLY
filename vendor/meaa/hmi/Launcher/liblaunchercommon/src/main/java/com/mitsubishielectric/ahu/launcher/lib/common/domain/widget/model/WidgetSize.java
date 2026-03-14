/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 13.04.20
 */
public enum WidgetSize {
    H100_W50(1F, 0.5F),
    H50_W100(0.5F, 1F),
    H50_W50(0.5F, 0.5F),
    H100_W33(1F, 0.33F);

    private final float mHeight;
    private final float mWidth;
    private int mMaxHeight;
    private int mMaxWidth;

    WidgetSize(float height, float width) {
        mHeight = height;
        mWidth = width;
    }

    //    TODO remove hardcoded sizes, replace with view dimens
    public void setWidgetPxSize(ScreenDiagonal screenDiagonal) {
        switch (screenDiagonal) {
            case L_7:
                H100_W50.mMaxHeight = 426;
                H100_W50.mMaxWidth = 388;
                break;
            case L_8_4:
                H100_W50.mMaxHeight = 475;
                H100_W50.mMaxWidth = 490;
                break;
            case L_10_1:
                H50_W50.mMaxHeight = 380;
                H50_W50.mMaxWidth = 928;
                H100_W50.mMaxHeight = 776;
                H100_W50.mMaxWidth = 928;
                break;
            case P_10_1:
                H50_W50.mMaxHeight = 772;
                H50_W50.mMaxWidth = 548;
                H50_W100.mMaxHeight = 772;
                H50_W100.mMaxWidth = 1104;
                break;
            case L_10_25:
                H100_W50.mMaxHeight = 556;
                H100_W50.mMaxWidth = 811;
                H100_W33.mMaxHeight = 556;
                H100_W33.mMaxWidth = 534;
                break;
        }
    }

    public float getWidth() {
        return mWidth;
    }

    public float getHeight() {
        return mHeight;
    }

    public int getMaxHeight() {
        return mMaxHeight;
    }

    public int getMaxWidth() {
        return mMaxWidth;
    }
}

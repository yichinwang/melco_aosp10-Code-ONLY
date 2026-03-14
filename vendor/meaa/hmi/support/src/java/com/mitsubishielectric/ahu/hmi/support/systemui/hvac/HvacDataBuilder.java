/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui.hvac;

import android.widget.RemoteViews;

/**
 * Created by taras.butkevych@globallogic.com on 21.01.21.
 */
public final class HvacDataBuilder {
    private int mWidth;
    private int mHeight;
    private RemoteViews mRemoteViews;
    private int[] mSeekBarResourceIds;
    private int[] mButtonsIds;
    private int mPositionX;
    private int mPositionY;

    public HvacDataBuilder setWidth(int width) {
        mWidth = width;
        return this;
    }

    public HvacDataBuilder setHeight(int height) {
        mHeight = height;
        return this;
    }

    public HvacDataBuilder setRemoteViews(RemoteViews remoteViews) {
        mRemoteViews = remoteViews;
        return this;
    }

    public HvacDataBuilder setSeekBarResourceIds(int[] seekBarResourceIds) {
        mSeekBarResourceIds = seekBarResourceIds.clone();
        return this;
    }

    public HvacDataBuilder setmButtonsIds(int[] buttonsIds) {
        mButtonsIds = buttonsIds.clone();
        return this;
    }

    public HvacDataBuilder setPositionX(int positionX) {
        mPositionX = positionX;
        return this;
    }

    public HvacDataBuilder setPositionY(int positionY) {
        mPositionY = positionY;
        return this;
    }

    public HvacData createHvacData() {
        return new HvacData(mWidth, mHeight, mRemoteViews, mSeekBarResourceIds, mButtonsIds, mPositionX, mPositionY);
    }
}
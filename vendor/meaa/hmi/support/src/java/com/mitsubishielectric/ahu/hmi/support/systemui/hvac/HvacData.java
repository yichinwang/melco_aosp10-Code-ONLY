/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui.hvac;

import android.os.Parcel;
import android.os.Parcelable;
import android.widget.RemoteViews;

/**
 * Created by taras.butkevych@globallogic.com on 21.01.21.
 */
public final class HvacData implements Parcelable {
    private static final String TAG = "HvacData";
    private final int mWidth;
    private final int mHeight;
    private final int mPositionX;
    private final int mPositionY;
    private final RemoteViews mRemoteViews;
    private final int[] mSeekBarResourceIds;
    private final int[] mButtonsIds;

    HvacData(int width, int height, RemoteViews remoteViews, int[] seekBarResourceIds,
                        int[] buttonsIds, int positionX, int positionY) {
        mWidth = width;
        mHeight = height;
        mRemoteViews = remoteViews;
        mSeekBarResourceIds = seekBarResourceIds.clone();
        mButtonsIds = buttonsIds.clone();
        mPositionX = positionX;
        mPositionY = positionY;
    }

    public int getWidth() {
        return mWidth;
    }

    public int getHeight() {
        return mHeight;
    }

    public int getPositionX() {
        return mPositionX;
    }

    public int getPositionY() {
        return mPositionY;
    }

    public RemoteViews getRemoteViews() {
        return mRemoteViews;
    }

    public int[] getSeekBarResourceIds() {
        return mSeekBarResourceIds.clone();
    }

    public int[] getButtonsIds() {
        return mButtonsIds.clone();
    }

    protected HvacData(Parcel in) {
        mWidth = in.readInt();
        mHeight = in.readInt();
        mPositionX = in.readInt();
        mPositionY = in.readInt();
        mRemoteViews = RemoteViews.CREATOR.createFromParcel(in);
        mSeekBarResourceIds = in.createIntArray();
        mButtonsIds = in.createIntArray();
    }

    /**
     * Flatten this object in to a Parcel.
     *
     * @param out   The Parcel in which the object should be written.
     * @param flags Additional flags about how the object should be written.
     *              May be 0 or PARCELABLE_WRITE_RETURN_VALUE.
     */
    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(mWidth);
        out.writeInt(mHeight);
        out.writeInt(mPositionX);
        out.writeInt(mPositionY);
        mRemoteViews.writeToParcel(out, 0);
        out.writeIntArray(mSeekBarResourceIds);
        out.writeIntArray(mButtonsIds);
    }

    public static final Creator<HvacData> CREATOR = new Creator<HvacData>() {
        @Override
        public HvacData createFromParcel(Parcel in) {
            return new HvacData(in);
        }

        @Override
        public HvacData[] newArray(int size) {
            return new HvacData[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }
}

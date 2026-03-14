/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import android.os.Parcel;
import android.os.Parcelable;

public enum EParkingState implements Parcelable {
    PARKING_STATE_ON,
    PARKING_STATE_OFF;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Parcelable.Creator<EParkingState> CREATOR =
            new Parcelable.Creator<EParkingState>() {
                @Override
                public EParkingState createFromParcel(final Parcel source) {
                    return EParkingState.values()[source.readInt()];
                }

                @Override
                public EParkingState[] newArray(final int size) {
                    return new EParkingState[size];
                }
            };
}

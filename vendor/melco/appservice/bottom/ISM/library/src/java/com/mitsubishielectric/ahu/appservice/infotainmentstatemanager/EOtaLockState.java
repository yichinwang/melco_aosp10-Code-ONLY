/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EOtaLockState implements Parcelable {
    OFF,
    ON;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EOtaLockState> CREATOR =
            new Creator<EOtaLockState>() {
                @Override
                public EOtaLockState createFromParcel(final Parcel source) {
                    return EOtaLockState.values()[source.readInt()];
                }

                @Override
                public EOtaLockState[] newArray(final int size) {
                    return new EOtaLockState[size];
                }
            };
}

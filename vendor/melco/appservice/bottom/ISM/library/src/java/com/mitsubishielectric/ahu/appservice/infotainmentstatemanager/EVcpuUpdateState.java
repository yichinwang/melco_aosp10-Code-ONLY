/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EVcpuUpdateState implements Parcelable {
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

    public static final Creator<EVcpuUpdateState> CREATOR =
            new Creator<EVcpuUpdateState>() {
                @Override
                public EVcpuUpdateState createFromParcel(final Parcel source) {
                    return EVcpuUpdateState.values()[source.readInt()];
                }

                @Override
                public EVcpuUpdateState[] newArray(final int size) {
                    return new EVcpuUpdateState[size];
                }
            };
}

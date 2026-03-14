/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum ENetConnectionStatus implements Parcelable {
    NETCONN_STATUS_NOT_CONNECTED,
    NETCONN_STATUS_CONNECTED,
    NETCONN_STATUS_CONNECTION_ONGOING,
    NETCONN_STATUS_CONNECTION_FAILED,
    NETCONN_STATUS_DEFAULT;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ENetConnectionStatus> CREATOR = new Creator<ENetConnectionStatus>() {
        @Override
        public ENetConnectionStatus createFromParcel(final Parcel source) {
            return ENetConnectionStatus.values()[source.readInt()];
        }

        @Override
        public ENetConnectionStatus[] newArray(final int size) {
            return new ENetConnectionStatus[size];
        }
    };
}

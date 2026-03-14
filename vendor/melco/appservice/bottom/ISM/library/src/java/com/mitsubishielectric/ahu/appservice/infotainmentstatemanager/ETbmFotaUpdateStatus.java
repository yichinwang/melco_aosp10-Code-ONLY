/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ETbmFotaUpdateStatus implements Parcelable {
    NOT_AVAILABLE,
    AVAILABLE,
    AVAILABLE_USER_OFF;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ETbmFotaUpdateStatus> CREATOR =
            new Creator<ETbmFotaUpdateStatus>() {
                @Override
                public ETbmFotaUpdateStatus createFromParcel(final Parcel source) {
                    return ETbmFotaUpdateStatus.values()[source.readInt()];
                }

                @Override
                public ETbmFotaUpdateStatus[] newArray(final int size) {
                    return new ETbmFotaUpdateStatus[size];
                }
            };
}

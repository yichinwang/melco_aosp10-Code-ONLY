/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EFotaUpdateState implements Parcelable {
    NOT_AVAILABLE,
    AVAILABLE,
    FINISHED,
    AVAILABLE_USER_OFF,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EFotaUpdateState> CREATOR =
            new Creator<EFotaUpdateState>() {
                @Override
                public EFotaUpdateState createFromParcel(final Parcel source) {
                    return EFotaUpdateState.values()[source.readInt()];
                }

                @Override
                public EFotaUpdateState[] newArray(final int size) {
                    return new EFotaUpdateState[size];
                }
            };
}

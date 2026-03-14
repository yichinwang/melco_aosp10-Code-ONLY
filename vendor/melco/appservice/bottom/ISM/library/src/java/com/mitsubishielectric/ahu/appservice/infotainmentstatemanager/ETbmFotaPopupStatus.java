/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ETbmFotaPopupStatus implements Parcelable {
    HIDE,
    SHOW;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ETbmFotaPopupStatus> CREATOR =
            new Creator<ETbmFotaPopupStatus>() {
                @Override
                public ETbmFotaPopupStatus createFromParcel(final Parcel source) {
                    return ETbmFotaPopupStatus.values()[source.readInt()];
                }

                @Override
                public ETbmFotaPopupStatus[] newArray(final int size) {
                    return new ETbmFotaPopupStatus[size];
                }
            };
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EHvacPopupStatus implements Parcelable {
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

    public static final Creator<EHvacPopupStatus> CREATOR =
            new Creator<EHvacPopupStatus>() {
                @Override
                public EHvacPopupStatus createFromParcel(final Parcel source) {
                    return EHvacPopupStatus.values()[source.readInt()];
                }

                @Override
                public EHvacPopupStatus[] newArray(final int size) {
                    return new EHvacPopupStatus[size];
                }
            };
}

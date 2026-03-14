/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EGeolocationPopupStatus implements Parcelable {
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

    public static final Creator<EGeolocationPopupStatus> CREATOR =
            new Creator<EGeolocationPopupStatus>() {
                @Override
                public EGeolocationPopupStatus createFromParcel(final Parcel source) {
                    return EGeolocationPopupStatus.values()[source.readInt()];
                }

                @Override
                public EGeolocationPopupStatus[] newArray(final int size) {
                    return new EGeolocationPopupStatus[size];
                }
            };
}

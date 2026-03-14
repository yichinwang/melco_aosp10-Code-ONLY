/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EAvailabilityType implements Parcelable {
    Unknown,
    ScreenOnOff,
    UserOnOff,
    BtWifiOnOff;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EAvailabilityType> CREATOR =
            new Creator<EAvailabilityType>() {
                @Override
                public EAvailabilityType createFromParcel(final Parcel source) {
                    return EAvailabilityType.values()[source.readInt()];
                }

                @Override
                public EAvailabilityType[] newArray(final int size) {
                    return new EAvailabilityType[size];
                }
            };
}

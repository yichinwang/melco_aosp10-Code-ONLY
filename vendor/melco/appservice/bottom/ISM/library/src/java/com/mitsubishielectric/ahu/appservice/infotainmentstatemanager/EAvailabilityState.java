/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EAvailabilityState implements Parcelable {
    UNAVAILABLE,
    AVAILABLE,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EAvailabilityState> CREATOR =
            new Creator<EAvailabilityState>() {
                @Override
                public EAvailabilityState createFromParcel(final Parcel source) {
                    return EAvailabilityState.values()[source.readInt()];
                }

                @Override
                public EAvailabilityState[] newArray(final int size) {
                    return new EAvailabilityState[size];
                }
            };
}

/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ESystemPowerOffState implements Parcelable {
    BLOCKED,
    NOT_BLOCKED;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ESystemPowerOffState> CREATOR =
            new Creator<ESystemPowerOffState>() {
                @Override
                public ESystemPowerOffState createFromParcel(final Parcel source) {
                    return ESystemPowerOffState.values()[source.readInt()];
                }

                @Override
                public ESystemPowerOffState[] newArray(final int size) {
                    return new ESystemPowerOffState[size];
                }
            };
}

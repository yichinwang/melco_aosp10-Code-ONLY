/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

/** This enum represents possible values for emergency call (E-Call) status */
public enum EECallStatus implements Parcelable {
    OFF,
    LEGISLATIVE_ON,
    PRIVATE_ON;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EECallStatus> CREATOR =
            new Creator<EECallStatus>() {
                @Override
                public EECallStatus createFromParcel(final Parcel source) {
                    return EECallStatus.values()[source.readInt()];
                }

                @Override
                public EECallStatus[] newArray(final int size) {
                    return new EECallStatus[size];
                }
            };
}

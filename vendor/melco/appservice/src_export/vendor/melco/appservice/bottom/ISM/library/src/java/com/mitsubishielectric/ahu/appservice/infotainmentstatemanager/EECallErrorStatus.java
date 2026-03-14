/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

/** This enum represents possible values for E-Call Error status */
public enum EECallErrorStatus implements Parcelable {
    OFF,
    ON;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EECallErrorStatus> CREATOR =
            new Creator<EECallErrorStatus>() {
                @Override
                public EECallErrorStatus createFromParcel(final Parcel source) {
                    return EECallErrorStatus.values()[source.readInt()];
                }

                @Override
                public EECallErrorStatus[] newArray(final int size) {
                    return new EECallErrorStatus[size];
                }
            };
}

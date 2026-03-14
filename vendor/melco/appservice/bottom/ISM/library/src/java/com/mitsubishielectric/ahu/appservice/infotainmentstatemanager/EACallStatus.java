/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

/** This enum represents possible values for assist call (A-Call) status */
public enum EACallStatus implements Parcelable {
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

    public static final Creator<EACallStatus> CREATOR =
            new Creator<EACallStatus>() {
                @Override
                public EACallStatus createFromParcel(final Parcel source) {
                    return EACallStatus.values()[source.readInt()];
                }

                @Override
                public EACallStatus[] newArray(final int size) {
                    return new EACallStatus[size];
                }
            };
}

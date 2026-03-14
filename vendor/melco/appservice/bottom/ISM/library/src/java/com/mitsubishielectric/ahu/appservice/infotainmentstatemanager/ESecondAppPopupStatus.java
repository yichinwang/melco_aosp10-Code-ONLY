/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

/** This enum represents possible values for 2nd Party App Popup Display status */
public enum ESecondAppPopupStatus implements Parcelable {
    INACTIVE,
    PENDING,
    DISPLAY;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ESecondAppPopupStatus> CREATOR =
            new Creator<ESecondAppPopupStatus>() {
                @Override
                public ESecondAppPopupStatus createFromParcel(final Parcel source) {
                    return ESecondAppPopupStatus.values()[source.readInt()];
                }

                @Override
                public ESecondAppPopupStatus[] newArray(final int size) {
                    return new ESecondAppPopupStatus[size];
                }
            };
}

/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EPhoneDisplayState implements Parcelable {
    HIDE,
    SHOW,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EPhoneDisplayState> CREATOR =
            new Creator<EPhoneDisplayState>() {
                @Override
                public EPhoneDisplayState createFromParcel(final Parcel source) {
                    return EPhoneDisplayState.values()[source.readInt()];
                }

                @Override
                public EPhoneDisplayState[] newArray(final int size) {
                    return new EPhoneDisplayState[size];
                }
            };
}

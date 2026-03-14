/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EPhoneCallState implements Parcelable {
    NOT_ACTIVE,
    ACTIVE,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EPhoneCallState> CREATOR =
            new Creator<EPhoneCallState>() {
                @Override
                public EPhoneCallState createFromParcel(final Parcel source) {
                    return EPhoneCallState.values()[source.readInt()];
                }

                @Override
                public EPhoneCallState[] newArray(final int size) {
                    return new EPhoneCallState[size];
                }
            };
}

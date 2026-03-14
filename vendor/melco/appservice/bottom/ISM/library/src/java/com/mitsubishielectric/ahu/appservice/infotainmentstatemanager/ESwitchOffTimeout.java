/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ESwitchOffTimeout implements Parcelable {
    MIN00,
    MIN20,
    MIN60,
    MIN180,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ESwitchOffTimeout> CREATOR =
            new Creator<ESwitchOffTimeout>() {
                @Override
                public ESwitchOffTimeout createFromParcel(final Parcel source) {
                    return ESwitchOffTimeout.values()[source.readInt()];
                }

                @Override
                public ESwitchOffTimeout[] newArray(final int size) {
                    return new ESwitchOffTimeout[size];
                }
            };
}

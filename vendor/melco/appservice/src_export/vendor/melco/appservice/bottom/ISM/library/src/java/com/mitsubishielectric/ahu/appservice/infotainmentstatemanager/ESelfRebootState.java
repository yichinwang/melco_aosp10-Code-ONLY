/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ESelfRebootState implements Parcelable {
    SELF_REBOOT_NOT_NEEDED,
    SELF_REBOOT_NEEDED,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ESelfRebootState> CREATOR =
            new Creator<ESelfRebootState>() {
                @Override
                public ESelfRebootState createFromParcel(final Parcel source) {
                    return ESelfRebootState.values()[source.readInt()];
                }

                @Override
                public ESelfRebootState[] newArray(final int size) {
                    return new ESelfRebootState[size];
                }
            };
}

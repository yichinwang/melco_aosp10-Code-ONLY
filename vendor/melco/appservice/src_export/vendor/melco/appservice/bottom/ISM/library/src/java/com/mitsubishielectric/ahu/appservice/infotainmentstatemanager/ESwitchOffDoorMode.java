/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ESwitchOffDoorMode implements Parcelable {
    OFF,
    ON,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ESwitchOffDoorMode> CREATOR =
            new Creator<ESwitchOffDoorMode>() {
                @Override
                public ESwitchOffDoorMode createFromParcel(final Parcel source) {
                    return ESwitchOffDoorMode.values()[source.readInt()];
                }

                @Override
                public ESwitchOffDoorMode[] newArray(final int size) {
                    return new ESwitchOffDoorMode[size];
                }
            };
}

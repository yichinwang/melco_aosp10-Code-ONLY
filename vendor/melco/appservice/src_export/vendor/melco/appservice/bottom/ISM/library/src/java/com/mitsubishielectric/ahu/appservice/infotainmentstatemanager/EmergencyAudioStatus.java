/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EmergencyAudioStatus implements Parcelable {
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

    public static final Creator<EmergencyAudioStatus> CREATOR =
            new Creator<EmergencyAudioStatus>() {
                @Override
                public EmergencyAudioStatus createFromParcel(final Parcel source) {
                    return EmergencyAudioStatus.values()[source.readInt()];
                }

                @Override
                public EmergencyAudioStatus[] newArray(final int size) {
                    return new EmergencyAudioStatus[size];
                }
            };
}

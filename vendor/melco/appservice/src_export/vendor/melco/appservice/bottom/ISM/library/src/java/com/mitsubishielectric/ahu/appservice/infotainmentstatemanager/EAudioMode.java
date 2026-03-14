/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EAudioMode implements Parcelable {
    // Initial stub state
    Unknown,
    // All sounds can be output.
    On,
    // Audio other than (except) Entertainment can be output.
    OnExEnt,
    // All sounds cannot be output. (Exclude some sounds automatically
    // output with V-CPU.)
    Off;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EAudioMode> CREATOR =
            new Creator<EAudioMode>() {
                @Override
                public EAudioMode createFromParcel(final Parcel source) {
                    return EAudioMode.values()[source.readInt()];
                }

                @Override
                public EAudioMode[] newArray(final int size) {
                    return new EAudioMode[size];
                }
            };
}

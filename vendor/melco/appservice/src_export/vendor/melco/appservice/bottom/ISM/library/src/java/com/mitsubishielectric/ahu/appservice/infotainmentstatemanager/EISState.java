/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EISState implements Parcelable {
    Unknown,
    Emergency,
    Abnormal,
    CameraRear,
    VcpuUpdate,
    OtaLock,
    ScreenOff,
    AntiTheft,
    MMI_OFF,
    LoadShed,
    Splash,
    Default;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EISState> CREATOR =
            new Creator<EISState>() {
                @Override
                public EISState createFromParcel(final Parcel source) {
                    return EISState.values()[source.readInt()];
                }

                @Override
                public EISState[] newArray(final int size) {
                    return new EISState[size];
                }
            };
}

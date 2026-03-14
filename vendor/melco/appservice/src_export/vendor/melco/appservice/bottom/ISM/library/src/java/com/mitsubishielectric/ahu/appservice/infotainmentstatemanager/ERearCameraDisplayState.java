/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ERearCameraDisplayState implements Parcelable {
    REAR_CAMERA_DISPLAYED,
    REAR_CAMERA_NOT_DISPLAYED,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ERearCameraDisplayState> CREATOR =
            new Creator<ERearCameraDisplayState>() {
                @Override
                public ERearCameraDisplayState createFromParcel(final Parcel source) {
                    return ERearCameraDisplayState.values()[source.readInt()];
                }

                @Override
                public ERearCameraDisplayState[] newArray(final int size) {
                    return new ERearCameraDisplayState[size];
                }
            };
}

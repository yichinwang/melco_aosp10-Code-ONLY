/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ESplashscreenState implements Parcelable {
    SPLASH_SCREEN_DISPLAYED,
    SPLASH_SCREEN_NOT_DISPLAYED,
    UNKNOWN;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ESplashscreenState> CREATOR =
            new Creator<ESplashscreenState>() {
                @Override
                public ESplashscreenState createFromParcel(final Parcel source) {
                    return ESplashscreenState.values()[source.readInt()];
                }

                @Override
                public ESplashscreenState[] newArray(final int size) {
                    return new ESplashscreenState[size];
                }
            };
}

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum EWifiMode implements Parcelable {
    WIFI_MODE_AP,
    WIFI_MODE_STA;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EWifiMode> CREATOR = new Creator<EWifiMode>() {
        @Override
        public EWifiMode createFromParcel(final Parcel source) {
            return EWifiMode.values()[source.readInt()];
        }

        @Override
        public EWifiMode[] newArray(final int size) {
            return new EWifiMode[size];
        }
    };
}

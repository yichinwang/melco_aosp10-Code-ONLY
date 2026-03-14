/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum EWifiStatus implements Parcelable {
    WIFI_STS_OFF,
    WIFI_STS_ON,
    WIFI_STS_SNA;


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EWifiStatus> CREATOR = new Creator<EWifiStatus>() {
        @Override
        public EWifiStatus createFromParcel(final Parcel source) {
            return EWifiStatus.values()[source.readInt()];
        }

        @Override
        public EWifiStatus[] newArray(final int size) {
            return new EWifiStatus[size];
        }
    };
}

/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import android.os.Parcel;
import android.os.Parcelable;

public enum ENetPath implements Parcelable {
    NONE(0),
    TBM(1),
    WIFI(2);

    private final int value;

    private ENetPath(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static ENetPath fromInteger(int value) {
        switch(value) {
            case 0: return NONE;
            case 1: return TBM;
            case 2: return WIFI;
            default: return null;
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ENetPath> CREATOR = new Creator<ENetPath>() {
        @Override
        public ENetPath createFromParcel(final Parcel source) {
            return ENetPath.values()[source.readInt()];
        }

        @Override
        public ENetPath[] newArray(final int size) {
            return new ENetPath[size];
        }
    };
}

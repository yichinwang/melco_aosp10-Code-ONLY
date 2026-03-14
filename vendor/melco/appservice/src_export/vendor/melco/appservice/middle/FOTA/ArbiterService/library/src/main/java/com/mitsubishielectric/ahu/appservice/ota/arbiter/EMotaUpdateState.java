/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter;

import android.os.Parcel;
import android.os.Parcelable;

public enum EMotaUpdateState implements Parcelable {
    MOTA_AVAILABLE(0),
    MOTA_NOTAVAILABLE(1);

    private final int value;

    private EMotaUpdateState(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static EMotaUpdateState fromInteger(int value) {
        switch(value) {
            case 0: return  MOTA_AVAILABLE;
            case 1: return MOTA_NOTAVAILABLE;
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

    public static final Creator<EMotaUpdateState> CREATOR = new Creator<EMotaUpdateState>() {
        @Override
        public EMotaUpdateState createFromParcel(final Parcel source) {
            return EMotaUpdateState.values()[source.readInt()];
        }

        @Override
        public EMotaUpdateState[] newArray(final int size) {
            return new EMotaUpdateState[size];
        }
    };
}

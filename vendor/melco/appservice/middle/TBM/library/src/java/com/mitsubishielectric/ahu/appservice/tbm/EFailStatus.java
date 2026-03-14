/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum EFailStatus implements Parcelable {
    FAIL_STATUS_NOT_PRESENT,
    FAIL_STATUS_PRESENT,
    DEFAULT;


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EFailStatus> CREATOR = new Creator<EFailStatus>() {
        @Override
        public EFailStatus createFromParcel(final Parcel source) {
            return EFailStatus.values()[source.readInt()];
        }

        @Override
        public EFailStatus[] newArray(final int size) {
            return new EFailStatus[size];
        }
    };
}

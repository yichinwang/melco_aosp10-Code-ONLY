/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum EBUBFailStatus implements Parcelable {
    BUB_FAIL_STATUS_NO_FAIL,
    BUB_FAIL_STATUS_MAINTENANCE_FAIL,
    BUB_FAIL_STATUS_DOWN_FAIL,
    BUB_FAIL_STATUS_DEFAULT;


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EBUBFailStatus> CREATOR = new Creator<EBUBFailStatus>() {
        @Override
        public EBUBFailStatus createFromParcel(final Parcel source) {
            return EBUBFailStatus.values()[source.readInt()];
        }

        @Override
        public EBUBFailStatus[] newArray(final int size) {
            return new EBUBFailStatus[size];
        }
    };
}

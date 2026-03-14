/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum EDataTXStatus implements Parcelable {
    DATATX_STATUS_IDLE,
    DATATX_STATUS_ONGOING,
    DATATX_STATUS_FAIL,
    DATATX_STATUS_SNA;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EDataTXStatus> CREATOR = new Creator<EDataTXStatus>() {
        @Override
        public EDataTXStatus createFromParcel(final Parcel source) {
            return EDataTXStatus.values()[source.readInt()];
        }

        @Override
        public EDataTXStatus[] newArray(final int size) {
            return new EDataTXStatus[size];
        }
    };
}

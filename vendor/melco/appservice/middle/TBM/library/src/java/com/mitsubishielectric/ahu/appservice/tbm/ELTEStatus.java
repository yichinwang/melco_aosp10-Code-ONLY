/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum ELTEStatus implements Parcelable {
    STATE_LTE_NONE,
    STATE_LTE_2G,
    STATE_LTE_3G,
    STATE_LTE_4G,
    STATE_LTE_E,
    STATE_LTE_H_PLUS,
    STATE_LTE_UNKNOWN;


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ELTEStatus> CREATOR = new Creator<ELTEStatus>() {
        @Override
        public ELTEStatus createFromParcel(final Parcel source) {
            return ELTEStatus.values()[source.readInt()];
        }

        @Override
        public ELTEStatus[] newArray(final int size) {
            return new ELTEStatus[size];
        }
    };
}

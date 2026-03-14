/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum EConciergeStatus implements Parcelable {
    CONCIERGE_STATUS_DISABLE,
    CONCIERGE_STATUS_ENABLE,
    CONCIERGE_STATUS_SNA;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EConciergeStatus> CREATOR = new Creator<EConciergeStatus>() {
        @Override
        public EConciergeStatus createFromParcel(final Parcel source) {
            return EConciergeStatus.values()[source.readInt()];
        }

        @Override
        public EConciergeStatus[] newArray(final int size) {
            return new EConciergeStatus[size];
        }
    };
}

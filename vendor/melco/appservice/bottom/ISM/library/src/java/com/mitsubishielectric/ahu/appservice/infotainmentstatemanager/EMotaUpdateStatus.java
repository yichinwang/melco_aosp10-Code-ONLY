/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

/** This enum represents possible values for MOTA status */
public enum EMotaUpdateStatus implements Parcelable {
    AVAILABLE,
    NOT_AVAILABLE;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EMotaUpdateStatus> CREATOR =
            new Creator<EMotaUpdateStatus>() {

                @Override
                public EMotaUpdateStatus createFromParcel(final Parcel source) {
                    return EMotaUpdateStatus.values()[source.readInt()];
                }

                @Override
                public EMotaUpdateStatus[] newArray(final int size) {
                    return new EMotaUpdateStatus[size];
                }
            };
}

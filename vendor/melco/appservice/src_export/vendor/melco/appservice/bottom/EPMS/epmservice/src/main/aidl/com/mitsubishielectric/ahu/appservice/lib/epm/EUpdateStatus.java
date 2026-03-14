/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.epm;

import android.os.Parcel;
import android.os.Parcelable;

/** Enumerates an update status */
public enum EUpdateStatus implements Parcelable {
    /** These values MUST be kept in sync with EUpdateResult in types.hal in EPMD! */
    NO_ERROR(0),
    WRITE_FW_FAILED(1),
    WRITE_CFG_FAILED(2),
    ENDPOINT_REBOOT_FAILED(3),
    VERISON_IS_NOT_MATCH(4),
    CHECK_VERSION_FAILED(5),
    OTHER_ERROR(6);

    private final int mErrNo;

    EUpdateStatus(int errNo) {
        mErrNo = errNo;
    }

    public static final Parcelable.Creator<EUpdateStatus> CREATOR =
            new Parcelable.Creator<EUpdateStatus>() {
                @Override
                public EUpdateStatus createFromParcel(Parcel source) {
                    return EUpdateStatus.values()[source.readInt()];
                }

                @Override
                public EUpdateStatus[] newArray(int size) {
                    return new EUpdateStatus[size];
                }
            };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(ordinal());
    }
}

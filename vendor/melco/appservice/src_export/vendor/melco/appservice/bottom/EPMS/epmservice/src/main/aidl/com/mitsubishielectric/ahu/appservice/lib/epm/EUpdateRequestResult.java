/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.epm;

import android.os.Parcel;
import android.os.Parcelable;

/** Enumerates result of update request */
public enum EUpdateRequestResult implements Parcelable {
    NO_ERROR(0),
    ENDPOINT_DISCONNECTED(1),
    APP_ERROR(2);

    private final int mErrNo;

    EUpdateRequestResult(int errNo) {
        mErrNo = errNo;
    }

    public static final Parcelable.Creator<EUpdateRequestResult> CREATOR =
            new Parcelable.Creator<EUpdateRequestResult>() {
                @Override
                public EUpdateRequestResult createFromParcel(Parcel source) {
                    return EUpdateRequestResult.values()[source.readInt()];
                }

                @Override
                public EUpdateRequestResult[] newArray(int size) {
                    return new EUpdateRequestResult[size];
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

/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.epm;

import android.os.Parcel;
import android.os.Parcelable;

/** Enumerates firmware version request results */
public enum EFwVersionRequestResult implements Parcelable {
    SUCCESS(0),
    FAILURE(1);

    private final int mErrNo;

    EFwVersionRequestResult(int errNo) {
        mErrNo = errNo;
    }

    public static final Parcelable.Creator<EFwVersionRequestResult> CREATOR =
            new Parcelable.Creator<EFwVersionRequestResult>() {
                @Override
                public EFwVersionRequestResult createFromParcel(Parcel source) {
                    return EFwVersionRequestResult.values()[source.readInt()];
                }

                @Override
                public EFwVersionRequestResult[] newArray(int size) {
                    return new EFwVersionRequestResult[size];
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

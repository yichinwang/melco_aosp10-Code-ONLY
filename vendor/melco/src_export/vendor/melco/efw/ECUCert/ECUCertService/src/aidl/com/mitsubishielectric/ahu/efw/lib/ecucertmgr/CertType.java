/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import android.os.Parcel;
import android.os.Parcelable;

public enum CertType implements Parcelable {
    DER,
    PEM,
    DER_BASE64;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Parcelable.Creator<CertType> CREATOR =
            new Parcelable.Creator<CertType>() {
                @Override
                public CertType createFromParcel(final Parcel source) {
                    return CertType.values()[source.readInt()];
                }

                @Override
                public CertType[] newArray(final int size) {
                    return new CertType[size];
                }
            };
}

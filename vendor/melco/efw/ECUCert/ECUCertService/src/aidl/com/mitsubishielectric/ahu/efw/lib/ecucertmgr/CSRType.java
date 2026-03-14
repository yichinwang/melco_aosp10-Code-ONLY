/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import android.os.Parcel;
import android.os.Parcelable;

public enum CSRType implements Parcelable {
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

    public static final Parcelable.Creator<CSRType> CREATOR =
            new Parcelable.Creator<CSRType>() {
                @Override
                public CSRType createFromParcel(final Parcel source) {
                    return CSRType.values()[source.readInt()];
                }

                @Override
                public CSRType[] newArray(final int size) {
                    return new CSRType[size];
                }
            };
}

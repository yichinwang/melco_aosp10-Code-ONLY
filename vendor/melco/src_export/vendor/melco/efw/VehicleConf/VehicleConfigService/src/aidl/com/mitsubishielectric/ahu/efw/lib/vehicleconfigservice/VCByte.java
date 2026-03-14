/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * VCByte.
 *
 * <p>Wrapper class for byte in order to be used as an out parameter.
 *
 * @version %I%, %G%
 */
public final class VCByte implements Parcelable {
    public byte value;

    public VCByte() {}

    public VCByte(Parcel in) {
        value = in.readByte();
    }

    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel out, int flags) {
        out.writeByte(value);
    }

    public void readFromParcel(Parcel in) {
        value = in.readByte();
    }

    public static final Parcelable.Creator<VCByte> CREATOR =
            new Parcelable.Creator<VCByte>() {
                public VCByte createFromParcel(Parcel in) {
                    return new VCByte(in);
                }

                public VCByte[] newArray(int size) {
                    return new VCByte[size];
                }
            };
}

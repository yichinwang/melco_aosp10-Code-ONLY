/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * VCInt.
 *
 * <p>Wrapper class for int in order to be used as an out parameter.
 *
 * @version %I%, %G%
 */
public final class VCInt implements Parcelable {
    public int value;

    public VCInt() {}

    public VCInt(Parcel in) {
        value = in.readInt();
    }

    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(value);
    }

    public void readFromParcel(Parcel in) {
        value = in.readInt();
    }

    public static final Parcelable.Creator<VCInt> CREATOR =
            new Parcelable.Creator<VCInt>() {
                public VCInt createFromParcel(Parcel in) {
                    return new VCInt(in);
                }

                public VCInt[] newArray(int size) {
                    return new VCInt[size];
                }
            };
}

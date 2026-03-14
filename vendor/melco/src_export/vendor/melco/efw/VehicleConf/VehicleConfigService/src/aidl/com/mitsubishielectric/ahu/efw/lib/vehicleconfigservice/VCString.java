/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * VCString.
 *
 * <p>Wrapper class for String in order to be used as an out parameter.
 *
 * @version %I%, %G%
 */
public final class VCString implements Parcelable {
    public String value;

    public VCString() {}

    public VCString(Parcel in) {
        value = in.readString();
    }

    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel out, int flags) {
        out.writeString(value);
    }

    public void readFromParcel(Parcel in) {
        value = in.readString();
    }

    public static final Parcelable.Creator<VCString> CREATOR =
            new Parcelable.Creator<VCString>() {
                public VCString createFromParcel(Parcel in) {
                    return new VCString(in);
                }

                public VCString[] newArray(int size) {
                    return new VCString[size];
                }
            };
}

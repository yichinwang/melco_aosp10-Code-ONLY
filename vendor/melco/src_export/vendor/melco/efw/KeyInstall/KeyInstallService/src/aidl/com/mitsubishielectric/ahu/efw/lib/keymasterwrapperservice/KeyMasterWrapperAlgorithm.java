/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import android.os.Parcel;
import android.os.Parcelable;

/*
 * Crypto operations algorithms which can be used by Key Master Wrapper
 */
public enum KeyMasterWrapperAlgorithm implements Parcelable {
    RSA,
    AES;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Parcelable.Creator<KeyMasterWrapperAlgorithm> CREATOR =
            new Parcelable.Creator<KeyMasterWrapperAlgorithm>() {
                @Override
                public KeyMasterWrapperAlgorithm createFromParcel(final Parcel source) {
                    return KeyMasterWrapperAlgorithm.values()[source.readInt()];
                }

                @Override
                public KeyMasterWrapperAlgorithm[] newArray(final int size) {
                    return new KeyMasterWrapperAlgorithm[size];
                }
            };
}

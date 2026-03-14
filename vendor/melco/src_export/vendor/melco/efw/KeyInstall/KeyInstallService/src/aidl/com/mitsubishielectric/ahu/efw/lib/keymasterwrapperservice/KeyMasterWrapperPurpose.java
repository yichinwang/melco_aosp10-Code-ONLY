/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import android.os.Parcel;
import android.os.Parcelable;

/*
 * Crypto operations purpose which can be used by Key Master Wrapper
 */
public enum KeyMasterWrapperPurpose implements Parcelable {
    ENCRYPT,
    DECRYPT,
    SIGN,
    VERIFY;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Parcelable.Creator<KeyMasterWrapperPurpose> CREATOR =
            new Parcelable.Creator<KeyMasterWrapperPurpose>() {
                @Override
                public KeyMasterWrapperPurpose createFromParcel(final Parcel source) {
                    return KeyMasterWrapperPurpose.values()[source.readInt()];
                }

                @Override
                public KeyMasterWrapperPurpose[] newArray(final int size) {
                    return new KeyMasterWrapperPurpose[size];
                }
            };
}

/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice;

import android.os.Parcel;
import android.os.Parcelable;

/*
 * Type of client certificate configuration (subject and issuer name)
 */
public enum ConfigType implements Parcelable {
    SAM,
    FOTA_MCPU,
    FOTA_VCPU,
    ECU,
    SECOND_PARTY;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Parcelable.Creator<ConfigType> CREATOR =
            new Parcelable.Creator<ConfigType>() {
                @Override
                public ConfigType createFromParcel(final Parcel source) {
                    return ConfigType.values()[source.readInt()];
                }

                @Override
                public ConfigType[] newArray(final int size) {
                    return new ConfigType[size];
                }
            };
}

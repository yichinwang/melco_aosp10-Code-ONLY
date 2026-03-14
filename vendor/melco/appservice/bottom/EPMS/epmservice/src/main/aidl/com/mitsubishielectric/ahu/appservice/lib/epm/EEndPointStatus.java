/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.epm;

import android.os.Parcel;
import android.os.Parcelable;

/** Enumerates an End Point status */
public enum EEndPointStatus implements Parcelable {
    UNCONFIRMED,
    NO_ERROR,
    FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED,
    BOOTLOADER_IS_CORRUPTED;

    private static final int CHECK_RESULT_NO_ERROR_NORMAL_OPERATION = 0;
    private static final int CHECK_RESULT_NO_ERROR_UNDER_UPDATE = 1;
    private static final int CHECK_RESULT_FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED = 2;
    private static final int CHECK_RESULT_BOOTLOADER_IS_CORRUPTED = 3;

    public static EEndPointStatus fromInt(int value) throws IllegalArgumentException {
        switch (value) {
            case CHECK_RESULT_NO_ERROR_NORMAL_OPERATION:
            case CHECK_RESULT_NO_ERROR_UNDER_UPDATE:
                return EEndPointStatus.NO_ERROR;
            case CHECK_RESULT_FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED:
                return EEndPointStatus.FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED;
            case CHECK_RESULT_BOOTLOADER_IS_CORRUPTED:
                return EEndPointStatus.BOOTLOADER_IS_CORRUPTED;
            default:
                throw new IllegalArgumentException("EPMS. EEndPointStatus: illegal value " + value);
        }
    }

    public static final Parcelable.Creator<EEndPointStatus> CREATOR =
            new Parcelable.Creator<EEndPointStatus>() {
                @Override
                public EEndPointStatus createFromParcel(Parcel source) {
                    return EEndPointStatus.values()[source.readInt()];
                }

                @Override
                public EEndPointStatus[] newArray(int size) {
                    return new EEndPointStatus[size];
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

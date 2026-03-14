/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

/** This enum represents possible values for abnormal display temperature popup status */
public enum EDisplayTempPopupStatus implements Parcelable {
    HIDE,
    SHOW;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EDisplayTempPopupStatus> CREATOR =
            new Creator<EDisplayTempPopupStatus>() {
                @Override
                public EDisplayTempPopupStatus createFromParcel(final Parcel source) {
                    return EDisplayTempPopupStatus.values()[source.readInt()];
                }

                @Override
                public EDisplayTempPopupStatus[] newArray(final int size) {
                    return new EDisplayTempPopupStatus[size];
                }
            };
}

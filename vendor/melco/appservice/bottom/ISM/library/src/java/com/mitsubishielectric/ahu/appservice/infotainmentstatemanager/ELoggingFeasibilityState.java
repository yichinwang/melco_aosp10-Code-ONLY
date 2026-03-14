/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

/** This enum represents possible values for logging key combination operation feasibility state */
public enum ELoggingFeasibilityState implements Parcelable {
    NOT_VALID,
    VALID;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ELoggingFeasibilityState> CREATOR =
            new Creator<ELoggingFeasibilityState>() {
                @Override
                public ELoggingFeasibilityState createFromParcel(final Parcel source) {
                    return ELoggingFeasibilityState.values()[source.readInt()];
                }

                @Override
                public ELoggingFeasibilityState[] newArray(final int size) {
                    return new ELoggingFeasibilityState[size];
                }
            };
}

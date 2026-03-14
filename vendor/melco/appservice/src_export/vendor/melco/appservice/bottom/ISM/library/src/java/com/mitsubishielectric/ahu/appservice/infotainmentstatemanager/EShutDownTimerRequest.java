/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EShutDownTimerRequest implements Parcelable {
    NO_WAIT,
    WAIT_REQUIRED;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EShutDownTimerRequest> CREATOR =
            new Creator<EShutDownTimerRequest>() {
                @Override
                public EShutDownTimerRequest createFromParcel(final Parcel source) {
                    return EShutDownTimerRequest.values()[source.readInt()];
                }

                @Override
                public EShutDownTimerRequest[] newArray(final int size) {
                    return new EShutDownTimerRequest[size];
                }
            };
}

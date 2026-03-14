/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Arrays;

public enum SOSCallStatus implements Parcelable {

    STATE_SOSCALL_NO_INDICATION(0),
    STATE_SOSCALL_SOS_BATTERY_FAIL(1),
    STATE_SOSCALL_SOS_FAIL(2),
    STATE_SOSCALL_SOS_CALL_ENDED(3),
    STATE_SOSCALL_SOS_CALL_ESTABLISH(4),
    STATE_SOSCALL_STARTING_SOS_FAIL(5),
    STATE_SOSCALL_INCOMING_SOS_CALL(6),
    STATE_SOSCALL_STARTING_SOS_1_PHASE(7),
    STATE_SOSCALL_STARTING_SOS_2_PHASE(8),
    STATE_SOSCALL_STARTING_SOS_AUTO(9),
    STATE_SOSCALL_SOS_LOW_BATTERY(10),
    STATE_SOSCALL_SNA(99);

    private final int mValue;

    SOSCallStatus(int value) {
        mValue = value;
    }

    public int getValue() {
        return mValue;
    }

    public static SOSCallStatus fromInt(int value) {
        return Arrays.stream(SOSCallStatus.values())
                .filter(s -> s.mValue == value)
                .findFirst()
                .orElse(STATE_SOSCALL_SNA);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<SOSCallStatus> CREATOR = new Creator<SOSCallStatus>() {

        @Override
        public SOSCallStatus createFromParcel(final Parcel source) {
            return SOSCallStatus.values()[source.readInt()];
        }

        @Override
        public SOSCallStatus[] newArray(final int size) {
            return new SOSCallStatus[Math.max(0, size)];
        }
    };
}

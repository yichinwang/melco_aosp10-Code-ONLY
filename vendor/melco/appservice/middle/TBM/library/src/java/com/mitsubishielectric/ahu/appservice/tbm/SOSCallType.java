/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Arrays;

public enum SOSCallType implements Parcelable {

    TYPE_SOSCALL_INITIALIZATION(0),
    TYPE_SOSCALL_NO_ACTIVE_SOS_CALL(1),
    TYPE_SOSCALL_MANUAL_SOS_CALL(2),
    TYPE_SOSCALL_AUTOMATIC_SOS_CALL(3),
    TYPE_SOSCALL_CALLBACK_SOS_CALL(4),
    TYPE_SOSCALL_CALLBACK_WAIT(5),
    TYPE_SOSCALL_SNA(7);

    private final int mValue;

    SOSCallType(int value) {
        mValue = value;
    }

    public int getValue() {
        return mValue;
    }

    public static SOSCallType fromInt(int value) {
        return Arrays.stream(SOSCallType.values())
                .filter(s -> s.mValue == value)
                .findFirst()
                .orElse(TYPE_SOSCALL_SNA);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<SOSCallType> CREATOR = new Creator<SOSCallType>() {

        @Override
        public SOSCallType createFromParcel(final Parcel source) {
            return SOSCallType.values()[source.readInt()];
        }

        @Override
        public SOSCallType[] newArray(final int size) {
            return new SOSCallType[Math.max(0, size)];
        }
    };
}

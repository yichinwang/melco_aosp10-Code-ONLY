/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Arrays;

public enum ESignalStrength implements Parcelable {

    SIGNAL_STRENGTH_LEVEL_0(0),
    SIGNAL_STRENGTH_LEVEL_1(1),
    SIGNAL_STRENGTH_LEVEL_2(2),
    SIGNAL_STRENGTH_LEVEL_3(3),
    SIGNAL_STRENGTH_LEVEL_4(4),
    SIGNAL_STRENGTH_LEVEL_5(5),
    SIGNAL_STRENGTH_LEVEL_SNA(7);

    private int mValue;

    ESignalStrength(int value) {
        mValue = value;
    }

    public static ESignalStrength fromInt(int value) {
        return Arrays.stream(ESignalStrength.values())
                .filter(s -> s.mValue == value)
                .findFirst()
                .orElse(ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA);
    }

    public int getValue() { return mValue; }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ESignalStrength> CREATOR = new Creator<ESignalStrength>() {
        @Override
        public ESignalStrength createFromParcel(final Parcel source) {
            return ESignalStrength.values()[source.readInt()];
        }

        @Override
        public ESignalStrength[] newArray(final int size) {
            return new ESignalStrength[size];
        }
    };
}

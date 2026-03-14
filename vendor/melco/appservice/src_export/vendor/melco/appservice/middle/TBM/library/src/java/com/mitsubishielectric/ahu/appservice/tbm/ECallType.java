/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum ECallType implements Parcelable {
    TYPE_CALL_NO_CALL,
    TYPE_CALL_ASSIST,
    TYPE_CALL_CONCIERGE,
    TYPE_CALL_ECALL,
    TYPE_CALL_CALLBACK,
    TYPE_CALL_ACNCALL,
    TYPE_CALL_ASSIST_1,
    TYPE_CALL_ASSIST_2,
    TYPE_CALL_ASSIST_3,
    TYPE_CALL_ASSIST_4,
    TYPE_CALL_SNA,
    TYPE_CALL_IVA;

    public boolean isAssistCall() {
        return this == ECallType.TYPE_CALL_ASSIST
                || this == ECallType.TYPE_CALL_ASSIST_1
                || this == ECallType.TYPE_CALL_ASSIST_2
                || this == ECallType.TYPE_CALL_ASSIST_3
                || this == ECallType.TYPE_CALL_ASSIST_4;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ECallType> CREATOR = new Creator<ECallType>() {
        @Override
        public ECallType createFromParcel(final Parcel source) {
            return ECallType.values()[source.readInt()];
        }

        @Override
        public ECallType[] newArray(final int size) {
            return new ECallType[size];
        }
    };
}

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Parcel;
import android.os.Parcelable;

public enum ECallStatus implements Parcelable {
    STATE_CALL_CALL_NOT_AVAILABLE,
    STATE_CALL_IDLE,
    STATE_CALL_DIALING,
    STATE_CALL_ATTEMPT_FAIL,
    STATE_CALL_CALL_ESTABLISHED,
    STATE_CALL_CALL_FAIL,
    STATE_CALL_CALL_ENDED,
    STATE_CALL_CALLBACK_WAIT,
    STATE_CALL_INCOMING_CALL,
    STATE_CALL_LOADING,
    STATE_CALL_MENU,
    STATE_CALL_AUTO_BCALL_LOADING,
    STATE_CALL_CALL_UPGRADE,
    STATE_CALL_SNA;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ECallStatus> CREATOR = new Creator<ECallStatus>() {
        @Override
        public ECallStatus createFromParcel(final Parcel source) {
            return ECallStatus.values()[source.readInt()];
        }

        @Override
        public ECallStatus[] newArray(final int size) {
            return new ECallStatus[size];
        }
    };
}

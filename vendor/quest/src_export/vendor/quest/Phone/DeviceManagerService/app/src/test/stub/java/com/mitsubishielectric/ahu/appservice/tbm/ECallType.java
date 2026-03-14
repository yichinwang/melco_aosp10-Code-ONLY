//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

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

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {

    }
}

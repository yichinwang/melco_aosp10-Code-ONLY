/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice;

import android.os.Parcel;
import android.os.Parcelable;

public class KeyPriorityPair implements Parcelable {

    private int mKeyCode;
    private int mKeyPrio;

    public int getKeyCode() {
        return mKeyCode;
    }

    public void setKeyCode(int keyCode) {
        mKeyCode = keyCode;
    }

    public int getKeyPrio() {
        return mKeyPrio;
    }

    public void setKeyPrio(int keyPrio) {
        mKeyPrio = keyPrio;
    }

    public KeyPriorityPair() {}

    public KeyPriorityPair(int keyCode, int keyPrio) {
        mKeyCode = keyCode;
        mKeyPrio = keyPrio;
    }

    public KeyPriorityPair(Parcel in) {
        mKeyCode = in.readInt();
        mKeyPrio = in.readInt();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mKeyCode);
        dest.writeInt(mKeyPrio);
    }

    public static final Parcelable.Creator<KeyPriorityPair> CREATOR =
            new Parcelable.Creator<KeyPriorityPair>() {
                public KeyPriorityPair createFromParcel(Parcel in) {
                    return new KeyPriorityPair(in);
                }

                public KeyPriorityPair[] newArray(int size) {
                    return new KeyPriorityPair[size];
                }
            };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getName() + "[");
        sb.append("mKeyCode: " + mKeyCode);
        sb.append("mKeyPrio: " + mKeyPrio);
        sb.append("]");
        return sb.toString();
    }
}

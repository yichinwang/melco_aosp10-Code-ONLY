/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class Extra implements Parcelable {

    private final String mKey;
    private final int mIntValue;

    public Extra(String key, int intValue) {
        mKey = key;
        mIntValue = intValue;
    }

    protected Extra(Parcel in) {
        mKey = in.readString();
        mIntValue = in.readInt();
    }

    public String getKey() {
        return mKey;
    }

    public int getIntValue() {
        return mIntValue;
    }

    public static final Creator<Extra> CREATOR = new Creator<Extra>() {
        @Override
        public Extra createFromParcel(Parcel in) {
            return new Extra(in);
        }

        @Override
        public Extra[] newArray(int size) {
            return new Extra[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mKey);
        dest.writeInt(mIntValue);
    }

    @Override
    public String toString() {
        return "Extra{" +
                "mKey='" + mKey + '\'' +
                ", mIntValue=" + mIntValue +
                '}';
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import android.os.Parcel;
import android.os.Parcelable;

// SecondAppSts class

public class SecondAppSts implements Parcelable {
    private String packageName;
    private boolean available;

    private SecondAppSts(Parcel in) {
        packageName = in.readString();
        available = in.readInt() != 0;
    }

    public SecondAppSts(String packageName, boolean available) {
        this.packageName = packageName;
        this.available = available;
    }

    public String getPackageName(){
        return this.packageName;
    }

    public boolean getAvailability(){
        return this.available;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(packageName);
        out.writeInt(available ? 1 : 0);
    }

    public static final Creator<SecondAppSts> CREATOR = new Creator<SecondAppSts>() {
        @Override
        public SecondAppSts createFromParcel(Parcel in) {
            return new SecondAppSts(in);
        }

        @Override
        public SecondAppSts[] newArray(int size) {
            return new SecondAppSts[size];
        }
    };
}

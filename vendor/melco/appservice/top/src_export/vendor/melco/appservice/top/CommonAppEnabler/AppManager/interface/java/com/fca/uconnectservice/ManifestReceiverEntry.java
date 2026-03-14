/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Objects;

/**
 * This class describes single entry of Manifest Receiver Declaration
 * meta-data in application manifest.
 */
public final class ManifestReceiverEntry implements Parcelable {

    private final String mEventName;
    private final String mClassName;

    public ManifestReceiverEntry(Parcel parcel) {
        mEventName = parcel.readString();
        mClassName = parcel.readString();
    }

    public ManifestReceiverEntry(String eventName, String className) {
        mEventName = eventName;
        mClassName = className;
    }

    public String getEventName() {
        return mEventName;
    }

    public String getClassName() {
        return mClassName;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(mEventName);
        out.writeString(mClassName);
    }

    public static final Creator<ManifestReceiverEntry> CREATOR =
            new Creator<ManifestReceiverEntry> () {
                    @Override
                    public ManifestReceiverEntry createFromParcel(Parcel in) {
                        return new ManifestReceiverEntry(in);
                    }

                    @Override
                    public ManifestReceiverEntry[] newArray(int size) {
                        return new ManifestReceiverEntry[size];
                    }
            };

    @Override
    public String toString() {
        return "[" + mEventName + "|" + mClassName + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        ManifestReceiverEntry otherEntry = (ManifestReceiverEntry) o;
        return mEventName.equals(otherEntry.getEventName()) &&
                mClassName.equals(otherEntry.getClassName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(mEventName, mClassName);
    }
}

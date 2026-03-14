/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public interface Parcelable {

    public interface Creator<T> {
        public T createFromParcel(Parcel source);
        public T[] newArray(int size);
    }

    public default int describeContents() {
        return 0;
    }

    public default void writeToParcel(Parcel out, int flags) {

    }
}
/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public interface Parcelable {

    public interface Creator<E> {
    }

    public void writeToParcel(Parcel dest, int flags);

    public int describeContents();

}

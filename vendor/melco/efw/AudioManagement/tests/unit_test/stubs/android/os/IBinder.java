/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public interface IBinder {
    Object FLAG_ONEWAY = null;

    void transact(int transaction_requestMic, Parcel data, Object o, Object flagOneway);
}

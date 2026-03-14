/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// RestoreStatusCallback.aidl
package com.fca.uconnectservice;

import android.os.Binder;
import android.os.RemoteException;

public interface IRestoreStatus {

    void registerCallback(IRestoreStatusCallback callback) throws RemoteException;

    void unregisterCallback(IRestoreStatusCallback callback) throws RemoteException;

    public static abstract class Stub extends Binder implements IRestoreStatus {

    }

}

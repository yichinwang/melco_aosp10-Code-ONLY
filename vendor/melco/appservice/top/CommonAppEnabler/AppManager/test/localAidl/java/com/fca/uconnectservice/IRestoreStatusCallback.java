/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// RestoreStatusCallback.aidl
package com.fca.uconnectservice;

import android.os.IInterface;
import android.os.RemoteException;

public interface IRestoreStatusCallback extends IInterface {

    void restoreComplete(boolean status) throws RemoteException;

}

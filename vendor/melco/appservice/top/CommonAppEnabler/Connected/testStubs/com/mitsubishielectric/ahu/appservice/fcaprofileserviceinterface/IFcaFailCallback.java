/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaFailCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFcaFailCallback extends IInterface {

    /**
     * Callback for profile action failures.
     */
    void onUploadSyncTypeFailed() throws RemoteException;
    void onDownloadSyncTypeFail() throws RemoteException;
    void onSetConnectedProfileDataFailed() throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaFailCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}

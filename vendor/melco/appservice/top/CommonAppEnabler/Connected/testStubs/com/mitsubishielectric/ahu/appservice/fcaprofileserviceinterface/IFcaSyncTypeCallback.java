/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaSyncTypeCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFcaSyncTypeCallback extends IInterface {
    /**
     * Callback interface to register for notification of sync type changes.
     */
    void onUploadSyncTypeChange(int newSyncType) throws RemoteException;
    void onDownloadSyncTypeChange(int newSyncType) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaSyncTypeCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}

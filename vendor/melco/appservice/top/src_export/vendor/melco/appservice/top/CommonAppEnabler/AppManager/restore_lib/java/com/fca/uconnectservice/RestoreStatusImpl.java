/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

import android.os.IBinder;
import android.os.RemoteException;

import com.fca.uconnectservice.IRestoreStatus;
import com.fca.uconnectservice.IRestoreStatusCallback;

public class RestoreStatusImpl {

    private final IBinder mBinder = new IRestoreStatus.Stub() {

        @Override
        public void registerCallback(IRestoreStatusCallback callback) {
            if (callback != null) {
                try {
                    new RestoreStatusNotifier().registerCallback(callback);
                    callback.restoreComplete(new RestoreStatus().getRestoreStatus());
                } catch (RemoteException e) {
                }
            }
        }

        @Override
        public void unregisterCallback(IRestoreStatusCallback callback) {
            if (callback != null) {
                new RestoreStatusNotifier().unregisterCallback(callback);
            }
        }
    };

    public IBinder getBinder() {
        return mBinder;
    }

}

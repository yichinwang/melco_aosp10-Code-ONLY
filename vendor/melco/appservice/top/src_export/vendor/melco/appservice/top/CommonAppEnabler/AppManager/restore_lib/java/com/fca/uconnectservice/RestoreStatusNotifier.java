/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

import android.os.RemoteException;
import android.os.RemoteCallbackList;

import com.fca.uconnectservice.IRestoreStatusCallback;

public class RestoreStatusNotifier {

    private static RemoteCallbackList<IRestoreStatusCallback> sCallbackList =
        new RemoteCallbackList<>();

    synchronized void notifyAllSubscribers() {
        boolean status = new RestoreStatus().getRestoreStatus();
        for (int i = sCallbackList.beginBroadcast() - 1; i >= 0; --i) {
            try {
                sCallbackList.getBroadcastItem(i).restoreComplete(status);
            } catch (SecurityException | RemoteException e) {
                //Do nothing
            }
        }
        sCallbackList.finishBroadcast();
    }

    synchronized void registerCallback(IRestoreStatusCallback callback) {
        if (callback != null) {
            sCallbackList.register(callback);
        }
    }

    synchronized void unregisterCallback(IRestoreStatusCallback callback) {
        if (callback != null) {
            sCallbackList.unregister(callback);
        }
    }

}

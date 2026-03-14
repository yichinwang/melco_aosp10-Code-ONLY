/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IManifestReceiverManager.aidl
package com.fca.uconnectservice;

import android.os.Binder;
import android.os.RemoteException;

public interface IManifestReceiverManager {
    /**
     * Register callback on the Manifest Receiver Declaration data list changes.
     *
     * @param callback to be notified of the Manifest Receiver Declaration data list changes.
     */
    void registerListener(IManifestReceiverCallback callback) throws RemoteException;

    /**
     * Unregister callback on the Manifest Receiver Declaration data list changes.
     *
     * @param callback to be notified of the Manifest Receiver Declaration data list changes.
     */
    void unregisterListener(IManifestReceiverCallback callback) throws RemoteException;

    public static abstract class Stub extends Binder implements IManifestReceiverManager {

    }

}

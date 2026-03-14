/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IManifestReceiverCallback.aidl
package com.fca.uconnectservice;

import android.os.IInterface;
import android.os.RemoteException;

import java.util.Map;

public interface IManifestReceiverCallback extends IInterface {

    /**
     * Notification about update of ManifestReceiverDeclaration
     * entries data list.
     * Argument is Map<String,ManifestReceiverEntry[]>
     * key is a package name, value is a list of all receivers of this package name.
     */
    void onDataListUpdated(Map<String,ManifestReceiverEntry[]> entriesMap) throws RemoteException;

    /**
     * Notification about addition of ManifestReceiverDeclaration
     * entry.
     */
    void onPackageDataAdded(String packageName, ManifestReceiverEntry[] entries) throws RemoteException;

    /**
     * Notification about removing of ManifestReceiverDeclaration
     * entry from data list.
     */
    void onPackageDataRemoved(String packageName) throws RemoteException;
}

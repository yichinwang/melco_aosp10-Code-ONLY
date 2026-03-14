/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.manifestreceiverdeclaration;

import android.annotation.NonNull;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnectservice.IManifestReceiverCallback;
import com.fca.uconnectservice.ManifestReceiverEntry;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A singleton that holds all of
 * the manifest receiver declaration
 * callbacks {@link com.fca.uconnectservice.ISecondAppStsCallback}.
 */
final class ManifestReceiverCallbacks {

    /**
     * Instance of this singleton. (Early Loading Singleton)
     */
    private static final ManifestReceiverCallbacks INSTANCE = new ManifestReceiverCallbacks();

    /**
     * The list of manifest receiver declaration callbacks.
     */
    private RemoteCallbackList<IManifestReceiverCallback> mCallbackList =
        new RemoteCallbackList<>();

    /**
     * Disabled constructor. Use {@link #getInstance()} instead.
     */
    private ManifestReceiverCallbacks() { }

    /**
     * Returns instance of this singleton.
     * Creates it if it does not exist yet.
     * @return Instance of this singleton
     */
    static ManifestReceiverCallbacks getInstance() {
        return INSTANCE;
    }

    /**
     * Registers callback on the Manifest Receiver Declaration data list changes.
     * @param non-null callback to be notified of the Manifest Receiver Declaration
     * data list changes.
     */
    void registerCallback(@NonNull IManifestReceiverCallback callback) {
        mCallbackList.register(callback);
    }

    /**
     * Unregisters callback on the Manifest Receiver Declaration data list changes.
     * @param non-null callback to be notified of the Manifest Receiver Declaration
     * data list changes.
     */
    void unregisterCallback(@NonNull IManifestReceiverCallback callback) {
        mCallbackList.unregister(callback);
    }

    /**
     * Notify subscribers with all entries stored in ManifestReceiverEntryHolder.
     * This method should be called only when the callback is registered, so client
     * could sync with ManifestReceiverEntryHolder.
     */
    synchronized void notifyEntriesAll() {
        // clients won't make any advantage from using Set, so we could transform it to an array
        Map<String, ManifestReceiverEntry[]> resMap =
                ManifestReceiverEntryHolder.getInstance().getAll().entrySet()
                .stream().collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().toArray(new ManifestReceiverEntry[0])));

        if (resMap.isEmpty()) {
            return;
        }

        for (int i = mCallbackList.beginBroadcast() - 1; i >= 0; --i) {
            try {
                mCallbackList.getBroadcastItem(i).onDataListUpdated(resMap);
            } catch (SecurityException | RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_MRD_NOTIFY_ALL_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        }
        mCallbackList.finishBroadcast();
    }

    /**
     * Notify subscribers with only entry, specified with packageName.
     * This method should be called when manifest declaration for the new app
     * is added.
     */
    synchronized void notifyEntryAdd(String packageName) {
        Set<ManifestReceiverEntry> entriesSet =
                ManifestReceiverEntryHolder.getInstance().getAll().get(packageName);

        if (entriesSet == null || entriesSet.isEmpty()) {
            return;
        }

        ManifestReceiverEntry[] entries =
                entriesSet.toArray(new ManifestReceiverEntry[0]);

        for (int i = mCallbackList.beginBroadcast() - 1; i >= 0; --i) {
            try {
                mCallbackList.getBroadcastItem(i).onPackageDataAdded(packageName, entries);
            } catch (SecurityException | RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_MRD_NOTIFY_ADD_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        }
        mCallbackList.finishBroadcast();
    }

    /**
     * Notify subscribers that entry, specified with packageName was removed.
     * This method should be called when app and it's manifest declaration is removed.
     */
    synchronized void noitifyEntryRemove(String packageName) {
        for (int i = mCallbackList.beginBroadcast() - 1; i >= 0; --i) {
            try {
                mCallbackList.getBroadcastItem(i).onPackageDataRemoved(packageName);
            } catch (SecurityException | RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_MRD_NOTIFY_REMOVE_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        }
        mCallbackList.finishBroadcast();
    }
}

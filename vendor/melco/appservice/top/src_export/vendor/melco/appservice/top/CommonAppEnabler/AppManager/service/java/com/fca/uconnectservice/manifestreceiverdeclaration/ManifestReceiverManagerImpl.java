/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.manifestreceiverdeclaration;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.IManifestReceiverCallback;
import com.fca.uconnectservice.IManifestReceiverManager;
import com.fca.uconnectservice.ManifestReceiverEntry;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverCallbacks;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverEntryHolder;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.os.IBinder;

/**
 * Implementation of the IBinder
 * from the {@link com.fca.uconnectservice.IManifestReceiverCallback}
 * Serves for register and unregister the notification calbacks
 * after bind.
 */
public final class ManifestReceiverManagerImpl {

    private final IBinder mBinder = new IManifestReceiverManager.Stub() {

        /**
         * Registers callback on the Manifest Receiver Declaration data list changes.
         * After regestration of the callback notification will be sent to
         * the all subscribers.
         * @param callback to be notified of the
         * Manifest Receiver Declaration data list changes.
        */
        @Override
        public void registerListener(IManifestReceiverCallback callback) {
            ManifestReceiverCallbacks callbacks =
                    ManifestReceiverCallbacks.getInstance();
            callbacks.registerCallback(callback);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_CALLBACK_ADDED,
                    Utils.getCallingPackage(AppManagerService.getContext()));
            ManifestReceiverEntryHolder holder =
                    ManifestReceiverEntryHolder.getInstance();
            callbacks.notifyEntriesAll();
        }

        /**
        * Unregisters callback on the Manifest Receiver Declaration data list changes.
        * @param callback to be notified of the Manifest Receiver Declaration data list changes.
        */
        @Override
        public void unregisterListener(IManifestReceiverCallback callback) {
            ManifestReceiverCallbacks.getInstance().
                    unregisterCallback(callback);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_CALLBACK_REMOVED,
                    Utils.getCallingPackage(AppManagerService.getContext()));
        }
    };

    /**
     * Returns this implementation as IBinder object.
     * @return IBinder object.
     */
    public IBinder getBinder() {
        return mBinder;
    }

}

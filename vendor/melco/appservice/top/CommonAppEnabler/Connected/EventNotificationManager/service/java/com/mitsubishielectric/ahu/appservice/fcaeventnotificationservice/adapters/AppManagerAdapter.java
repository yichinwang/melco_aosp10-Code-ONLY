/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters;

import android.annotation.NonNull;
import android.os.Parcelable;
import android.os.RemoteException;

import com.fca.uconnectservice.IManifestReceiverCallback;
import com.fca.uconnectservice.IManifestReceiverManager;
import com.fca.uconnectservice.ManifestReceiverEntry;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import java.util.HashMap;
import java.util.Map;

public final class AppManagerAdapter implements ICaeAdapter<IManifestReceiverManager> {

    // Early Loading Singletone
    private final static AppManagerAdapter INSTANCE = new AppManagerAdapter();

    public static AppManagerAdapter getInstance() {
        return INSTANCE;
    }

    private AppManagerAdapter() {}

    private IManifestReceiverManager mManifestReceiverInterface = null;

    @Override
    public boolean initializeConnection(@NonNull IManifestReceiverManager manifestReceiver) {
        if (isAdapterInitialized()) {
             terminateConnection();
        }
        mManifestReceiverInterface = manifestReceiver;
        boolean result = false;
        try {
            mManifestReceiverInterface.registerListener(mManifestReceiverCallback);
            result = true;
        } catch (RemoteException e) {
            MLog.e(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mManifestReceiverInterface.unregisterListener(mManifestReceiverCallback);
            } catch (RemoteException e) {
                MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                        FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
            } finally {
                mManifestReceiverInterface = null;
            }
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mManifestReceiverInterface != null;
    }

    private final IManifestReceiverCallback mManifestReceiverCallback =
            new IManifestReceiverCallback.Stub() {

        @Override
        public void onDataListUpdated(Map map) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_DATA_UPDATE);

            if (map == null) {
                return;
            }

            HashMap<String, Parcelable[]> manifestDeclarationMap =
                    (HashMap<String, Parcelable[]>) map;
            for (Map.Entry<String, Parcelable[]> entry : manifestDeclarationMap.entrySet()) {

                String packageName = entry.getKey();
                if (packageName == null || packageName.isEmpty()) {
                    continue;
                }

                for (Parcelable parcelable : entry.getValue()) {
                    ManifestReceiverEntry item = (ManifestReceiverEntry) parcelable;
                    EventsDispatcher.getInstance().addAppToSubscribers(
                            item.getEventName(),
                            packageName,
                            item.getClassName());
                }
            }
        }

        @Override
        public void onPackageDataAdded(String packageName, ManifestReceiverEntry[] entries) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_PACKAGE_DATA_ADDED);

            if (packageName == null || packageName.isEmpty()) {
                return;
            }

            for (ManifestReceiverEntry entry : entries) {
                EventsDispatcher.getInstance().addAppToSubscribers(
                        entry.getEventName(),
                        packageName,
                        entry.getClassName());
            }
        }

        @Override
        public void onPackageDataRemoved(String packageName) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_PACKAGE_DATA_REMOVED);

            EventsDispatcher.getInstance().removeAppFromSubscribers(packageName);
        }
    };
}

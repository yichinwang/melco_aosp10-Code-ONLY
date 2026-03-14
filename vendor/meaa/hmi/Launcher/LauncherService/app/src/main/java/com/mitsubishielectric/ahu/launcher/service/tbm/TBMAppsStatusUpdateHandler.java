/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.tbm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.preference.PreferenceManager;

import com.mitsubishielectric.ahu.hmi.common.appsdisabler.TBMAppsStatusHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.ITBMAppsStatusUpdatedListener;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */

public class TBMAppsStatusUpdateHandler {
    private static final String LOG_TAG = TBMAppsStatusUpdateHandler.class.getSimpleName();

    private RemoteCallbackList<ITBMAppsStatusUpdatedListener> mListeners;
    private final Context mApplicationContext;

    public TBMAppsStatusUpdateHandler(Context context) {
        mApplicationContext = context.getApplicationContext();
    }

    public void init() {
        GLog.d(LOG_TAG, "init()");
        mListeners = new RemoteCallbackList<>();
        GLog.d(LOG_TAG, "created RemoteCallbackList=" + mListeners);

        BroadcastReceiver tBMAppsStatusBroadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                int appStatusCode = intent.getIntExtra(TBMAppsStatusHelper.APP_CODE_EXTRA_KEY, 0);
                GLog.d(LOG_TAG, "onReceive(); appStatusCode = " + appStatusCode);
                PreferenceManager.getDefaultSharedPreferences(context)
                        .edit().putInt(TBMAppsStatusHelper.APP_CODE_EXTRA_KEY, appStatusCode).apply();
                notifyListenersForStatusUpdate(appStatusCode);
            }
        };

        mApplicationContext.registerReceiver(tBMAppsStatusBroadcastReceiver,
                new IntentFilter(TBMAppsStatusHelper.BROADCAST_ACTION_NOTIFY_LAUNCHER));
    }

    private void notifyListenersForStatusUpdate(int newCode) {
        int count = mListeners.beginBroadcast();
        for (int i = 0; i < count; i++) {
            ITBMAppsStatusUpdatedListener listener = mListeners.getBroadcastItem(i);
            try {
                listener.onAppsStatusUpdated(newCode);
            } catch (RemoteException e) {
                GLog.d(LOG_TAG, "Error occurred while notifying the tbm code is updated");
            }
        }
        mListeners.finishBroadcast();
    }

    public int registerOnTBMAppsStatusUpdatedListener(ITBMAppsStatusUpdatedListener listener) {
        GLog.d(LOG_TAG, "registerTBMAppsStatusUpdatedListener(); listener = " + listener
                + " RemoteCallbackList=" + mListeners.toString() + " list size=" + mListeners.getRegisteredCallbackCount());
        mListeners.register(listener);
        return retrieveAppStatusCode();
    }

    public void unregisterOnTBMAppsStatusUpdatedListener(ITBMAppsStatusUpdatedListener listener) {
        GLog.d(LOG_TAG, "unregisterTBMAppsStatusUpdatedListener(); listener = " + listener
                + " RemoteCallbackList=" + mListeners.toString() + " list size=" + mListeners.getRegisteredCallbackCount());
        mListeners.unregister(listener);
    }

    private int retrieveAppStatusCode() {
        int appStatusCode = PreferenceManager.getDefaultSharedPreferences(mApplicationContext)
                .getInt(TBMAppsStatusHelper.APP_CODE_EXTRA_KEY, 0);
        GLog.d(LOG_TAG, "retrieveAppStatusCode(); appStatusCode = " + appStatusCode);
        return appStatusCode;
    }
}

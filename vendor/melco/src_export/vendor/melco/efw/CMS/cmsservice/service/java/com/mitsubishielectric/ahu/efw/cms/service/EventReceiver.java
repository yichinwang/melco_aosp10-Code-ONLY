/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventReceiver extends BroadcastReceiver implements CmsComponent.IEventReceiver {

    private static final LogdogCMS mLog = new LogdogCMSImpl(LogDogEnums.LogDogClass.EVENT_RECEIVER);
    private final List<EventListener> mListeners = new ArrayList<>();

    private final ExecutorService mExecutor = Executors.newSingleThreadExecutor();

    @NonNull
    public static IntentFilter getFilter() {
        IntentFilter result = new IntentFilter();
        result.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        result.addAction(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        result.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        return result;
    }

    @Override
    public void onReceive(@NonNull Context context, @NonNull Intent intent) {
        mLog.m(LogDogEnums.EventReceiverEnum.ON_RECEIVE, intent.getAction());
        mExecutor.submit(() -> handle(intent));
    }

    public void registerListener(@NonNull EventListener l) {
        synchronized (mListeners) {
            mListeners.add(l);
        }
    }

    public void unregisterListener(@NonNull EventListener l) {
        synchronized (mListeners) {
            mListeners.remove(l);
        }
    }

    public void handle(@NonNull Intent intent) {
        mLog.m(LogDogEnums.EventReceiverEnum.HANDLE, intent.getAction());
        String action = intent.getAction();
        if (!getFilter().hasAction(action)) {
            throw new IllegalArgumentException("Unknown action: " + action);
        }
        notify(intent);
    }

    private void notify(@NonNull Intent i) {
        mLog.m(LogDogEnums.EventReceiverEnum.NOTIFY, i.getAction());
        synchronized (mListeners) {
            mListeners.forEach(l -> l.onEvent(i));
        }
    }
}

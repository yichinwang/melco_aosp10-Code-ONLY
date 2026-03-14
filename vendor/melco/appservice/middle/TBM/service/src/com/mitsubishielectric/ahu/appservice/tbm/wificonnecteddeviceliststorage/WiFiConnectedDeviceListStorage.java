/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wificonnecteddeviceliststorage;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaDeviceListChange;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListChangeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Arrays;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCDLS_NOTIFY_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCDLS_SUBSCRIBE_WITH_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCDLS_UNSUBSCRIBE_WITH_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * This class is implements realization on notification about current
 * wifi device list and changes in the list
 */
public final class WiFiConnectedDeviceListStorage implements IWiFiConnectedDeviceInfo,
        IWiFiDeviceListChangeListener {

    private RemoteCallbackList<IFcaDeviceListChange> mListeners;
    private String[] mDevices = new String[]{};

    public WiFiConnectedDeviceListStorage(RemoteCallbackList<IFcaDeviceListChange> listeners) {
        mListeners = Objects.requireNonNull(listeners, "TBM.WiFiConnectedDeviceListStorage: " +
                "listeners list should be not null");
    }

    @Override
    public String[] getWifiConnectedDeviceList() {
        return Arrays.copyOf(mDevices, mDevices.length);
    }

    @Override
    public boolean subscribe(IFcaDeviceListChange listener) {
        if (listener == null) {
            MLog.w(TBM_FUNCTION_ID, WFCDLS_SUBSCRIBE_WITH_NULL);
            return false;
        } else {
            notifyListener(listener, mDevices);
            return mListeners.register(listener);
        }
    }

    @Override
    public boolean unsubscribe(IFcaDeviceListChange listener) {
        if (listener == null) {
            MLog.w(TBM_FUNCTION_ID, WFCDLS_UNSUBSCRIBE_WITH_NULL);
            return false;
        } else {
            return mListeners.unregister(listener);
        }
    }

    @Override
    public synchronized void onDeviceListChanged(String[] deviceList) {
        mDevices = deviceList.clone();
        notifyAllListeners();
    }

    private void notifyAllListeners() {
        int n_listeners = mListeners.beginBroadcast();
        try {
            for (int i = 0; i < n_listeners; ++i) {
                notifyListener(mListeners.getBroadcastItem(i), mDevices);
            }
        }
        finally {
            mListeners.finishBroadcast();
        }
    }

    private void notifyListener(IFcaDeviceListChange listener, String[] deviceList) {
        try {
            listener.onDeviceListChanged(Arrays.copyOf(deviceList, deviceList.length));
        } catch (RemoteException e) {
            logException(WFCDLS_NOTIFY_EXCEPTION, e);
        }
    }
}

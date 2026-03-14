/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFDLP_ADD_EXISTS_LISTENERS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_DEV_LIST_PROC_NOTIFICATION;

/**
 * This class is responsible for notification internal listeners about
 * wifi devices list changes.
 */
public final class WiFiDeviceListProcessor implements IWiFiDeviceListProcessor {

    private List<IWiFiDeviceListChangeListener> mListeners = new ArrayList<>();
    private String[] mDeviceNames = new String[]{};

    @Override
    public synchronized void onDeviceListNotification(String[] deviceList) {
        Objects.requireNonNull(deviceList, "TBM.WiFiDeviceListProcessor." +
                " Devices list should not be null");
        if (!Arrays.equals(mDeviceNames, deviceList)) {
            mDeviceNames = Arrays.copyOf(deviceList, deviceList.length);
            MLog.i(TBM_FUNCTION_ID, WF_DEV_LIST_PROC_NOTIFICATION, Arrays.toString(deviceList));
            for (IWiFiDeviceListChangeListener listener : mListeners) {
                listener.onDeviceListChanged(mDeviceNames);
            }
        }
    }

    /**
     * Subscribe to get notification about wifi devices list changes
     * @param listener - callback
     */
    public void subscribe(IWiFiDeviceListChangeListener listener) {
        Objects.requireNonNull(listener, "TBM.WiFiDeviceListProcessor." +
                " Listener should be not null");

        if (!mListeners.contains(listener)) {
            mListeners.add(listener);
            listener.onDeviceListChanged(mDeviceNames);
        } else {
            MLog.w(TBM_FUNCTION_ID, WFDLP_ADD_EXISTS_LISTENERS);
        }
    }

}

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSS_NOTIF_PROC_LISTENER_EXISTS;

/**
 * Wi-Fi SSID notifications processor implementation. It's responsibility is to provide internal
 * subscription for changes in Wi-Fi SSID notifications from V-Cpu
 */
public final class WiFiSsidNotificationProcessor implements IWiFiSsidNotificationProcessor {
    private List<IWiFiSsidChangeListener> mListenerList = new ArrayList<>();
    private String mWiFiSSIDPrevious = "";

    @Override
    public void onSsidReceive(String ssid) {
        if (!ssid.equals(mWiFiSSIDPrevious)) {
            for (IWiFiSsidChangeListener listener : mListenerList) {
                listener.onSsidChanged(ssid);
            }
            mWiFiSSIDPrevious = ssid;
        }
    }

    /**
     * Subscribe to get notified when Wi-Fi SSID changes
     *
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(IWiFiSsidChangeListener listener) {
        Objects.requireNonNull(listener, "TBM." + this.getClass().getSimpleName()
                + ": callback provided in subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onSsidChanged(mWiFiSSIDPrevious);
        } else {
            MLog.i(TBM_FUNCTION_ID, WFSS_NOTIF_PROC_LISTENER_EXISTS, listener.toString());
        }
    }
}

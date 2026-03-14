/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WIFI_STS_CONTAINS_THIS_LISTENER;

/**
 * Wi-Fi status notifications processor implementation. It's responsibility is to provide internal
 * subscription for changes in Wi-Fi status notifications from V-Cpu
 */
public final class WiFiStatusProcessor implements IWiFiStatusProcessor {
    private List<IWiFiStatusProcessorListener> mListenerList = new ArrayList<>();
    private EWifiStatus mWiFiStatusPrevious = EWifiStatus.WIFI_STS_SNA;

    @Override
    public void onWiFiStatus(EWifiStatus status) {
        if (status != mWiFiStatusPrevious) {
            for (IWiFiStatusProcessorListener listener : mListenerList) {
                listener.onWiFiStatusChanged(status);
            }
            mWiFiStatusPrevious = status;
        }
    }

    /**
     * Subscribe to get notified when Wi-Fi status changes
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(IWiFiStatusProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM." + this.getClass().getSimpleName()
                + ": callback provided in subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onWiFiStatusChanged(mWiFiStatusPrevious);
        } else {
            MLog.w(TBM_FUNCTION_ID, WIFI_STS_CONTAINS_THIS_LISTENER);
        }
    }
}

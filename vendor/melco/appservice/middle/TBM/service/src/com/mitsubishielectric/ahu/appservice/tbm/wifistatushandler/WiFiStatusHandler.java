/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.GlobLtmDataStorage;
import com.mitsubishielectric.ahu.appservice.tbm.ServiceInfoDataStorage;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.IWiFiCommandSender;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessorListener;

import java.util.Objects;

/**
 * Implementation of IWiFiStatusHandler interface
 */
public final class WiFiStatusHandler implements IWiFiStatusHandler, IWiFiStatusProcessorListener {

    private final IWiFiCommandSender mWiFiCommandSender;
    private EWifiStatus mWifiStatus = EWifiStatus.WIFI_STS_SNA;

    public WiFiStatusHandler(IWiFiCommandSender wifiCommandSender) {
        mWiFiCommandSender = Objects.requireNonNull(wifiCommandSender, "TBM.WiFiStatusHandler:"
                + " IWiFiCommandSender can't be null");
    }

    @Override
    public synchronized EWifiStatus getWifiStatus() {
        return mWifiStatus;
    }

    @Override
    public boolean setWiFiOnOff(boolean isOn) {
        return mWiFiCommandSender.setWifiOnOff(isOn);
    }

    @Override
    public synchronized void onWiFiStatusChanged(EWifiStatus status) {
        if (status != EWifiStatus.WIFI_STS_SNA) {
            byte wifiReqValue = (byte) (status == EWifiStatus.WIFI_STS_ON ? 1 : 0);
            ServiceInfoDataStorage.setWifiReq(wifiReqValue);
            GlobLtmDataStorage.setWifiReq(wifiReqValue);
        }
        mWifiStatus = status;
    }
}

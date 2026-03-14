/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.INetworkBindingProcessor;

/**
 * WiFiPasswordHandling - is a container class for storing units related to WiFi password
 * handling.
 */
public final class WiFiPasswordHandling {

    private static final int TBM_PORT = 8081;

    private final IWiFiPasswordSocketClient mWiFiPasswordSocketClient;
    private final IWiFiPasswordHandler mWiFiPasswordHandler;

    public WiFiPasswordHandling(IWiFiPasswordChangeListener listener, boolean isWifiEnabled,
            EArchitectureType architectureType, INetworkBindingProcessor networkBindingProcessor) {
        if (isWifiEnabled) {
            String tbmIpAddress;
            if (architectureType == EArchitectureType.ATL_HI) {
                tbmIpAddress = "192.168.4.35";
            } else {
                tbmIpAddress = "192.168.200.1";
            }
            mWiFiPasswordSocketClient =
                    new WiFiPasswordSocketClient(new SocketAdapter(tbmIpAddress, TBM_PORT));
            mWiFiPasswordHandler = new WiFiPasswordHandler(mWiFiPasswordSocketClient, listener,
                    networkBindingProcessor);
        } else {
            mWiFiPasswordSocketClient = null;
            mWiFiPasswordHandler = new WiFiDisabledPasswordHandler();
        }
    }

    public IWiFiPasswordHandler getWiFiPasswordHandler() {
        return mWiFiPasswordHandler;
    }
}

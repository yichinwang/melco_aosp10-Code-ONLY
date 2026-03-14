/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ClientWifiConnectionCallbackEnum.ON_CONNECT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ClientWifiConnectionCallbackEnum.ON_DISCONNECT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ClientWifiConnectionCallbackEnum.ON_NUM_CLIENTS_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ClientWifiConnectionCallbackEnum.ON_STATE_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CLIENT_WIFI_CONNECTION_CALLBACK;

import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;

public class ClientWifiConnectionCallback
        implements WifiManager.SoftApVendorCallback, WifiManager.SoftApCallback {
    private static final LogdogCMS mLogdog = new LogdogCMSImpl(CLIENT_WIFI_CONNECTION_CALLBACK);

    private final ClientWifiConnectionManager mClientWifiConnectionManager;

    ClientWifiConnectionCallback(@NonNull ClientWifiConnectionManager clientWifiConnectionManager) {
        mClientWifiConnectionManager = clientWifiConnectionManager;
    }

    @Override
    public void onStateChanged(int state, int failureReason) {
        mLogdog.m(ON_STATE_CHANGED, state, failureReason);
        if (WifiManager.WIFI_AP_STATE_DISABLED == state) {
            mClientWifiConnectionManager.disconnectAll();
        }
    }

    @Override
    public void onNumClientsChanged(int numClients) {
        mLogdog.m(ON_NUM_CLIENTS_CHANGED, numClients);
        // CMS ignore onNumClientsChanged (CACAQ-19050)
    }

    @Override
    public void onConnect(@NonNull String mac, @NonNull String txMac) {
        mLogdog.m(ON_CONNECT, mac, txMac);
        mClientWifiConnectionManager.connectClient(mac, txMac);
    }

    @Override
    public void onDisconnect(@NonNull String mac, @NonNull String txMac, int reason) {
        mLogdog.m(ON_DISCONNECT, mac, txMac, reason);
        mClientWifiConnectionManager.disconnectClient(mac, txMac, reason);
    }
}

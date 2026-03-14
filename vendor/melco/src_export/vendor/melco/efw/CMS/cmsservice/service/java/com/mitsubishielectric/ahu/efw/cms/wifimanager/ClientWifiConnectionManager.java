/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ClientWifiConnectionManagerEnum.CONNECT_CLIENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ClientWifiConnectionManagerEnum.DISCONNECT_ALL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ClientWifiConnectionManagerEnum.DISCONNECT_CLIENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CLIENT_WIFI_CONNECTION_MANAGER;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.CallbackManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.utils.SetMultiMap;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

public class ClientWifiConnectionManager {
    private static final LogdogCMS mLogdog = new LogdogCMSImpl(CLIENT_WIFI_CONNECTION_MANAGER);

    private final SetMultiMap<String, String> mConnectedClients = new SetMultiMap<>();

    private final Object mLock = new Object();
    private final CallbackManager mCallbackManager;

    public ClientWifiConnectionManager(@NonNull CallbackManager cbManager) {
        mLogdog.m(LogDogEnums.ClientWifiConnectionManagerEnum.CLIENT_WIFI_CONNECTION_MANAGER);
        mCallbackManager = cbManager;
    }

    public boolean connectClient(@NonNull String mac, @NonNull String txMac) {
        boolean result;
        synchronized (mLock) {
            mLogdog.m(CONNECT_CLIENT, mac, txMac);
            mCallbackManager.notifyWifiApClientConnected(mac, txMac);
            result = mConnectedClients.put(txMac, mac);
        }
        return result;
    }

    public boolean disconnectClient(@NonNull String mac, @NonNull String txMac, int reason) {
        boolean result;
        synchronized (mLock) {
            mLogdog.m(DISCONNECT_CLIENT, mac, txMac, reason);
            mCallbackManager.notifyWifiApClientDisconnected(mac, txMac, reason);
            result = mConnectedClients.remove(txMac, mac);
        }
        return result;
    }

    public void disconnectAll() {
        synchronized (mLock) {
            mLogdog.m(DISCONNECT_ALL);
            mConnectedClients
                    .asMap()
                    .forEach(
                            (wifiApMac, devices) -> {
                                devices.forEach(
                                        deviceMac -> {
                                            disconnectClient(
                                                    deviceMac,
                                                    wifiApMac,
                                                    Constants.DISCONNECT_REASON_DISASSOCIATION);
                                        });
                            });
        }
    }
}

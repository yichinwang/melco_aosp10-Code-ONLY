/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

public class ClientWifiConnectionCallbackTest extends BaseLogCompareTest {

    private ClientWifiConnectionManager mClientWifiConnectionManager;
    private ClientWifiConnectionCallback mClientWifiConnectionCallback;

    private final String CLIENT_MAC = "aa:00:aa:00:aa:00";
    private final String SERVER_MAC = "bb:00:bb:00:bb:00";

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mClientWifiConnectionManager = mock(ClientWifiConnectionManager.class);
        mClientWifiConnectionCallback = new ClientWifiConnectionCallback(
                mClientWifiConnectionManager);
    }

    public void testOnStateChangedWifiDisabled() {
        int state = WifiManager.WIFI_AP_STATE_DISABLED;
        int failureReason = 0;
        mClientWifiConnectionCallback.onStateChanged(state, failureReason);
        verify(mClientWifiConnectionManager).disconnectAll();
    }

    public void testOnStateChangedWifiEnabled() {
        int state = WifiManager.WIFI_AP_STATE_ENABLED;
        int failureReason = 0;
        mClientWifiConnectionCallback.onStateChanged(state, failureReason);
        verify(mClientWifiConnectionManager, times(0)).disconnectAll();
    }

    public void testOnNumClientsChanged() {
        int numClients = 1;
        mClientWifiConnectionCallback.onNumClientsChanged(numClients);
        verify(mClientWifiConnectionManager, times(0)).disconnectAll();
        verify(mClientWifiConnectionManager, times(0)).connectClient(any(), any());
        verify(mClientWifiConnectionManager, times(0)).disconnectClient(any(), any(), anyInt());
    }

    public void testOnConnect() {
        mClientWifiConnectionCallback.onConnect(CLIENT_MAC, SERVER_MAC);
        verify(mClientWifiConnectionManager).connectClient(CLIENT_MAC, SERVER_MAC);
    }

    public void testOnDisconnectOOR() {
        int reason = Constants.DISCONNECT_REASON_OOR;
        mClientWifiConnectionCallback.onDisconnect(CLIENT_MAC, SERVER_MAC, reason);
        verify(mClientWifiConnectionManager)
                .disconnectClient(CLIENT_MAC, SERVER_MAC, reason);
    }

    public void testOnDisconnectDisassociation() {
        int reason = Constants.DISCONNECT_REASON_DISASSOCIATION;
        mClientWifiConnectionCallback.onDisconnect(CLIENT_MAC, SERVER_MAC, reason);
        verify(mClientWifiConnectionManager)
                .disconnectClient(CLIENT_MAC, SERVER_MAC, reason);
    }
}
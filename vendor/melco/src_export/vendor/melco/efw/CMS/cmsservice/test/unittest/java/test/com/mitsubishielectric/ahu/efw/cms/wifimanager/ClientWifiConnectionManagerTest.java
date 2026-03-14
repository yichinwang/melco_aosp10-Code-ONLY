/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.CallbackManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

public class ClientWifiConnectionManagerTest extends BaseLogCompareTest {

    private ClientWifiConnectionManager mClientWifiConnectionManager;
    private CallbackManager mCallbackManager;

    private final String CLIENT_MAC = "aa:00:aa:00:aa:00";
    private final String SERVER_MAC = "bb:00:bb:00:bb:00";

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mCallbackManager = getCallbackManager();
        mClientWifiConnectionManager = new ClientWifiConnectionManager(getCallbackManager());
    }

    public void testConnectClient() {
        mClientWifiConnectionManager.connectClient(CLIENT_MAC, SERVER_MAC);
        verify(mCallbackManager).notifyWifiApClientConnected(CLIENT_MAC, SERVER_MAC);
    }

    public void testDisconnectClient() {
        mClientWifiConnectionManager.disconnectClient(CLIENT_MAC, SERVER_MAC,
                Constants.DISCONNECT_REASON_DISASSOCIATION);
        verify(mCallbackManager).notifyWifiApClientDisconnected(CLIENT_MAC, SERVER_MAC,
                Constants.DISCONNECT_REASON_DISASSOCIATION);
    }

    public void testDisconnectAllNoClients() {
        mClientWifiConnectionManager.disconnectAll();
        verify(mCallbackManager, times(0))
                .notifyWifiApClientDisconnected(any(), any(), anyInt());
    }

    public void testDisconnectAllOneClient() {
        mClientWifiConnectionManager.connectClient(CLIENT_MAC, SERVER_MAC);
        verify(mCallbackManager).notifyWifiApClientConnected(CLIENT_MAC, SERVER_MAC);

        mClientWifiConnectionManager.disconnectAll();
        verify(mCallbackManager).notifyWifiApClientDisconnected(CLIENT_MAC, SERVER_MAC,
                Constants.DISCONNECT_REASON_DISASSOCIATION);
    }
}
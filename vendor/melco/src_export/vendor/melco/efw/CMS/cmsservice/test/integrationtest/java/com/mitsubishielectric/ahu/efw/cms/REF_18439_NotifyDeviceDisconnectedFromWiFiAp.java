/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.net.wifi.WifiManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

public class REF_18439_NotifyDeviceDisconnectedFromWiFiAp extends BaseOnAppStartIntegrationTest {
    private ICallbackManager mCallbackManager;
    private IConnectionManagementServiceListener mListenerMock;
    private static final String CLIENT_MAC_1 = "aa:00:aa:00:aa:00";
    private static final String CLIENT_MAC_2 = "00:aa:00:aa:00:aa";
    private static final String SERVER_MAC = "11:00:11:00:11:00";

    @Override
    protected void setUp() {
        super.setUp();
        mCallbackManager = getCmsContext().getLocalService(ICallbackManager.class);
        mListenerMock = mock(IConnectionManagementServiceListener.class);
        mCallbackManager.registerListener(mListenerMock);
    }

    @Override
    protected void tearDown() throws Exception {
        mCallbackManager.unregisterListener(mListenerMock);
        mListenerMock = null;
        super.tearDown();
    }

    public void testNotifyWifiApClientDisconnected() throws RemoteException {
        getWifiManagerRepr().notifyDeviceDisconnected(
                CLIENT_MAC_1,
                CLIENT_MAC_1,
                Constants.DISCONNECT_REASON_DISASSOCIATION);
        getWifiManagerRepr().notifyDeviceDisconnected(
                CLIENT_MAC_1,
                SERVER_MAC,
                Constants.DISCONNECT_REASON_OOR);

        verify(mListenerMock).notifyWifiApClientDisconnected(
                eq(CLIENT_MAC_1),
                eq(CLIENT_MAC_1),
                eq(Constants.DISCONNECT_REASON_DISASSOCIATION));
        verify(mListenerMock).notifyWifiApClientDisconnected(
                eq(CLIENT_MAC_1),
                eq(SERVER_MAC),
                eq(Constants.DISCONNECT_REASON_OOR));
    }

    public void testNotifyWifiApStateDisabled() throws RemoteException {
        getWifiManagerRepr().notifyDeviceConnected(CLIENT_MAC_1, SERVER_MAC);
        getWifiManagerRepr().notifyDeviceConnected(CLIENT_MAC_2, SERVER_MAC);

        getWifiManagerRepr().notifyWifiApState(WifiManager.WIFI_AP_STATE_DISABLED);

        verify(mListenerMock, timeout(100)).notifyWifiApClientDisconnected(
                eq(CLIENT_MAC_1),
                eq(SERVER_MAC),
                eq(Constants.DISCONNECT_REASON_DISASSOCIATION));
        verify(mListenerMock, timeout(100)).notifyWifiApClientDisconnected(
                eq(CLIENT_MAC_2),
                eq(SERVER_MAC),
                eq(Constants.DISCONNECT_REASON_DISASSOCIATION));
    }
}
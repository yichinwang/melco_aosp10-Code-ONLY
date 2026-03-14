/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.SocketStub;
import com.mitsubishielectric.ahu.appservice.tbm.environment.WifiPasswordEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.SocketAdapter;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;

@PrepareForTest(SocketAdapter.class)
public class REF_10226_10238_WifiStateSubscriptionTest extends WifiPasswordEnvironment {
    private static final EWifiStatus STATUS = EWifiStatus.WIFI_STS_ON;
    private static final String SSID = "Wifi SSID";
    private static final String PASSWORD = "Wifi password";
    private static final byte[] S_ATL_MI_P_NET_SSID_DATA = new byte[SSID.length() + 1];

    @Override
    public void setExternalInteractions() throws Exception {
        super.setExternalInteractions();
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);
        enablePNetWifi();
        setUpNotificationHandler();
        System.arraycopy(SSID.getBytes(), 0, S_ATL_MI_P_NET_SSID_DATA, 1, SSID.length());
    }

    @Override
    public void onNewSocket(SocketStub socket) {
        SocketStub.SocketInputStream inputStream = socket.getInputStream();
        inputStream.addBytesToRead(new byte[]{0, 0, 0, 0, 3, 1});
    }

    @Test
    public void testWifiStateSubscription() throws Exception {
        waitNotifyStartComplete();
        testAtlMi();

        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        testAtlHi();

        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        testPNet();

        testOnWifiPasswordChanged();
    }

    private void testAtlMi() throws Exception {
        CpuCommand statusCmd = new CpuCommand(0x40, 0x81, new byte[17]);
        statusCmd.data[16] = 1; // WifiSts = ON;
        CpuCommand ssidCmd = new CpuCommand(0x40, 0x84, S_ATL_MI_P_NET_SSID_DATA);

        testOnWifiStatusChanged(statusCmd);
        testOnWifiSsidChanged(ssidCmd);
    }

    private void testAtlHi() throws Exception {
        CpuCommand statusCmd = new CpuCommand(0x40, 0x82, new byte[33]);
        statusCmd.data[32] = 1; // WifiSts = ON;
        CpuCommand ssidCmd = new CpuCommand(0x40, 0x91, new byte[54]);
        System.arraycopy(SSID.getBytes(), 0, ssidCmd.data, 0, SSID.length());

        testOnWifiStatusChanged(statusCmd);
        testOnWifiSsidChanged(ssidCmd);
    }

    private void testPNet() throws Exception {
        CpuCommand statusCmd = new CpuCommand(0x40, 0x95, new byte[4]);
        statusCmd.data[3] = 1; // WiFi_Confirm = ON;
        CpuCommand ssidCmd = new CpuCommand(0x40, 0x84, S_ATL_MI_P_NET_SSID_DATA);

        testOnWifiStatusChanged(statusCmd);
        testOnWifiSsidChanged(ssidCmd);
    }

    private void testOnWifiStatusChanged(CpuCommand command) throws Exception {
        ITbmService service = getTbmService();
        IFcaWiFiStateChange listener = mock(IFcaWiFiStateChange.class);
        service.registerWiFiStateChange(listener);
        clearInvocations(listener);

        mTbmNotificationHandler.onReceiveCmd(command);
        verify(listener).onWiFiStsChanged(STATUS);

        service.unregisterWiFiStateChange(listener);
    }

    private void testOnWifiSsidChanged(CpuCommand command) throws Exception {
        ITbmService service = getTbmService();
        IFcaWiFiStateChange listener = mock(IFcaWiFiStateChange.class);
        service.registerWiFiStateChange(listener);
        clearInvocations(listener);

        mTbmNotificationHandler.onReceiveCmd(command);
        verify(listener).onWiFiSSIDChanged(SSID);

        service.unregisterWiFiStateChange(listener);
    }

    private void testOnWifiPasswordChanged() throws Exception {
        ITbmService service = getTbmService();
        IFcaWiFiStateChange listener = mock(IFcaWiFiStateChange.class);
        service.registerWiFiStateChange(listener);
        clearInvocations(listener);

        service.setWifiPassword(PASSWORD);
        verify(listener).onWiFiPasswordChanged(PASSWORD);

        service.unregisterWiFiStateChange(listener);
    }
}

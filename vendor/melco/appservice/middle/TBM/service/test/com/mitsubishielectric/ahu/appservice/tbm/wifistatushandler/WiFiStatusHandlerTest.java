/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler;

import static junit.framework.Assert.assertEquals;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.IWiFiCommandSender;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public final class WiFiStatusHandlerTest {
    @Mock
    private IWiFiCommandSender mWiFiCommandSenderMock;

    private WiFiStatusHandler mWiFiStatusHandler;

    @Before
    public void setUp() {
        mWiFiStatusHandler = new WiFiStatusHandler(mWiFiCommandSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void testNullPointerException() {
        new WiFiStatusHandler(null);
    }

    @Test
    public void testGetWifiStatus() {
        mWiFiStatusHandler.onWiFiStatusChanged(EWifiStatus.WIFI_STS_OFF);
        assertEquals(EWifiStatus.WIFI_STS_OFF, mWiFiStatusHandler.getWifiStatus());

        mWiFiStatusHandler.onWiFiStatusChanged(EWifiStatus.WIFI_STS_SNA);
        assertEquals(EWifiStatus.WIFI_STS_SNA, mWiFiStatusHandler.getWifiStatus());

        mWiFiStatusHandler.onWiFiStatusChanged(EWifiStatus.WIFI_STS_ON);
        assertEquals(EWifiStatus.WIFI_STS_ON, mWiFiStatusHandler.getWifiStatus());
    }

    @Test
    public void testSetWifiOnOff() {
        mWiFiStatusHandler.setWiFiOnOff(false);
        verify(mWiFiCommandSenderMock, times(1)).setWifiOnOff(false);

        mWiFiStatusHandler.setWiFiOnOff(true);
        verify(mWiFiCommandSenderMock, times(1)).setWifiOnOff(true);
    }
}

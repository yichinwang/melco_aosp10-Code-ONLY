/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class WiFiStatusDisabledHandlerTest {
    private WiFiStatusDisabledHandler mWiFiStatusDisabledHandler;

    @Before
    public void setUp() throws Exception {
        mWiFiStatusDisabledHandler = new WiFiStatusDisabledHandler();
    }

    @Test
    public void getWifiStatus() {
        assertNull(mWiFiStatusDisabledHandler.getWifiStatus());
    }

    @Test
    public void setWiFiOnOff() {
        assertFalse(mWiFiStatusDisabledHandler.setWiFiOnOff(true));
        assertFalse(mWiFiStatusDisabledHandler.setWiFiOnOff(false));
    }
}
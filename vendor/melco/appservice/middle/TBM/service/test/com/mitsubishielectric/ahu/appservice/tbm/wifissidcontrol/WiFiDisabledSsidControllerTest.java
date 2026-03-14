/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class WiFiDisabledSsidControllerTest {
    private WiFiDisabledSsidController mWiFiDisabledSsidController;

    @Before
    public void setUp() throws Exception {
        mWiFiDisabledSsidController = new WiFiDisabledSsidController();
    }

    @Test
    public void getWifiSSID() {
        assertNull(mWiFiDisabledSsidController.getWifiSSID());
    }

    @Test
    public void setWifiSSID() {
        String ssid = "SSID";
        assertFalse(mWiFiDisabledSsidController.setWifiSSID(ssid));
    }
}
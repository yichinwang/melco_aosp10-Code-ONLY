/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class WiFiDisabledPasswordHandlerTest {
    private WiFiDisabledPasswordHandler mWiFiDisabledPasswordHandler;

    @Before
    public void setUp() throws Exception {
        mWiFiDisabledPasswordHandler = new WiFiDisabledPasswordHandler();
    }

    @Test
    public void getPassword() {
        assertNull(mWiFiDisabledPasswordHandler.getPassword());
    }

    @Test
    public void setPassword() {
        String password = "password";
        assertFalse(mWiFiDisabledPasswordHandler.setPassword(password));
    }
}
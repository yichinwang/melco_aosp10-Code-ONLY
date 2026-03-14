/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wificonnecteddeviceliststorage;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaDeviceListChange;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class WiFiConnectedDeviceDisabledInfoTest {
    @Mock
    private IFcaDeviceListChange mListenerMock;

    private WiFiConnectedDeviceDisabledInfo mWiFiConnectedDeviceDisabledInfo;
    @Before
    public void setUp() {
        mWiFiConnectedDeviceDisabledInfo = new WiFiConnectedDeviceDisabledInfo();
    }

    @Test
    public void getWifiConnectedDeviceList() {
        assertNull(mWiFiConnectedDeviceDisabledInfo.getWifiConnectedDeviceList());
    }

    @Test
    public void subscribe() {
        assertFalse(mWiFiConnectedDeviceDisabledInfo.subscribe(mListenerMock));
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void unsubscribe() {
        assertFalse(mWiFiConnectedDeviceDisabledInfo.unsubscribe(mListenerMock));
        verifyZeroInteractions(mListenerMock);
    }
}
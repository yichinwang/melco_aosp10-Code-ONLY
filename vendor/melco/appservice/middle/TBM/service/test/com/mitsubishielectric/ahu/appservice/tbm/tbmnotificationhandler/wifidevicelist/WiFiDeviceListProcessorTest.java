/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class WiFiDeviceListProcessorTest {

    @Mock
    private IWiFiDeviceListChangeListener mListener;

    private WiFiDeviceListProcessor mWiFiDeviceListProcessor;

    @Before
    public void setUp() throws Exception {
        mWiFiDeviceListProcessor = new WiFiDeviceListProcessor();
    }

    @Test (expected = NullPointerException.class)
    public void onDeviceListNotificationWithNull() {
        mWiFiDeviceListProcessor.onDeviceListNotification(null);
    }

    @Test (expected = NullPointerException.class)
    public void subscribeWithNull() {
        mWiFiDeviceListProcessor.subscribe(null);
    }

    @Test
    public void onDeviceListNotification() {
        String[] devices = new String[]{"dev-1", "dev2"};

        mWiFiDeviceListProcessor.subscribe(mListener);
        mWiFiDeviceListProcessor.onDeviceListNotification(devices);

        verify(mListener, times(1)).onDeviceListChanged(new String[]{});
        verify(mListener, times(1)).onDeviceListChanged(devices);
    }

    @Test
    public void subscribeWithEmptyDevList() {
        mWiFiDeviceListProcessor.subscribe(mListener);

        verify(mListener, times(1)).onDeviceListChanged(new String[]{});
    }

    @Test
    public void subscribeTwiceWithEmptyDevList() {
        mWiFiDeviceListProcessor.subscribe(mListener);
        mWiFiDeviceListProcessor.subscribe(mListener);

        verify(mListener, times(1)).onDeviceListChanged(new String[]{});
    }

    @Test
    public void subscribeWithNotEmptyList() {
        String[] devices = new String[]{"dev-1", "dev2"};

        mWiFiDeviceListProcessor.onDeviceListNotification(devices);
        mWiFiDeviceListProcessor.subscribe(mListener);

        verify(mListener, times(1)).onDeviceListChanged(devices);
    }

    @Test
    public void testOnDeviceListNotificationEmptyList() {
        mWiFiDeviceListProcessor.subscribe(mListener);
        verify(mListener, times(1)).onDeviceListChanged(new String[0]);
        mWiFiDeviceListProcessor.onDeviceListNotification(new String[0]);
        verifyNoMoreInteractions(mListener);
    }
}

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus;

import static com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus.WIFI_STS_OFF;
import static com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus.WIFI_STS_ON;
import static com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus.WIFI_STS_SNA;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class WiFiStatusProcessorTest {
    @Mock
    IWiFiStatusProcessorListener mListenerMock1;
    @Mock
    IWiFiStatusProcessorListener mListenerMock2;
    @Test
    public void oneSubscriberTest() {
        WiFiStatusProcessor uut = new WiFiStatusProcessor();
        uut.subscribe(mListenerMock1);
        uut.onWiFiStatus(WIFI_STS_ON);
        uut.onWiFiStatus(WIFI_STS_ON);
        verify(mListenerMock1, times(1)).onWiFiStatusChanged(WIFI_STS_SNA);
        verify(mListenerMock1, times(1)).onWiFiStatusChanged(WIFI_STS_ON);
    }
    @Test
    public void twoSubscribersTest() {
        WiFiStatusProcessor uut = new WiFiStatusProcessor();
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock1);
        uut.onWiFiStatus(WIFI_STS_ON);
        uut.onWiFiStatus(WIFI_STS_OFF);
        verify(mListenerMock1, times(1)).onWiFiStatusChanged(WIFI_STS_ON);
        verify(mListenerMock1, times(1)).onWiFiStatusChanged(WIFI_STS_SNA);
        verify(mListenerMock1, times(1)).onWiFiStatusChanged(WIFI_STS_OFF);
    }
    /* Test to see if Processor would not fail if notified without subscribers */
    @Test
    public void noSubscribersTest() {
        WiFiStatusProcessor uut = new WiFiStatusProcessor();
        uut.onWiFiStatus(WIFI_STS_ON);
    }
}
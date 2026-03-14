/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class WiFiSsidNotificationProcessorTest {

    private final String wfpoint = "WiFi_Point_1";

    private WiFiSsidNotificationProcessor mProcessor;

    @Mock
    private IWiFiSsidChangeListener mListenerMock1;

    @Mock
    private IWiFiSsidChangeListener mListenerMock2;

    @Before
    public void setUp() throws Exception {
        mProcessor = new WiFiSsidNotificationProcessor();
    }

    @Test
    public void onNewSsidReceive() {
        mProcessor.subscribe(mListenerMock1);
        mProcessor.onSsidReceive(wfpoint);

        verify(mListenerMock1, times(1)).onSsidChanged(wfpoint);
    }

    @Test
    public void onOldSsidReceive() {
        mProcessor.subscribe(mListenerMock1);
        for (int i = 0; i < 100; i++) {
            mProcessor.onSsidReceive(wfpoint);
        }

        verify(mListenerMock1, times(1)).onSsidChanged(wfpoint);
    }

    @Test
    public void SubscribeNew() {
        mProcessor.onSsidReceive(wfpoint);
        mProcessor.subscribe(mListenerMock1);
        mProcessor.subscribe(mListenerMock2);

        verify(mListenerMock1, times(1)).onSsidChanged(wfpoint);
        verify(mListenerMock2, times(1)).onSsidChanged(wfpoint);
    }

    @Test
    public void SubscribeOld() {
        mProcessor.onSsidReceive(wfpoint);
        for (int i = 0; i < 100; i++) {
            mProcessor.subscribe(mListenerMock1);
            mProcessor.subscribe(mListenerMock2);
        }

        verify(mListenerMock1, times(1)).onSsidChanged(wfpoint);
        verify(mListenerMock2, times(1)).onSsidChanged(wfpoint);
    }
}
/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatesubscription;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class WiFiStateDisabledSubscriptionTest {
    @Mock
    private IFcaWiFiStateChange mListenerMock;

    private WiFiStateDisabledSubscription mWiFiStateDisabledSubscription;

    @Before
    public void setUp() throws Exception {
        mWiFiStateDisabledSubscription = new WiFiStateDisabledSubscription();
    }

    @Test
    public void subscribe() {
        assertFalse(mWiFiStateDisabledSubscription.subscribe(mListenerMock));
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void unsubscribe() {
        assertFalse(mWiFiStateDisabledSubscription.unsubscribe(mListenerMock));
        verifyZeroInteractions(mListenerMock);
    }
}
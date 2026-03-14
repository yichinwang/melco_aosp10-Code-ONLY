/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.INetworkBindingProcessor;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

@RunWith(MockitoJUnitRunner.class)
public class WiFiPasswordHandlerTest {
    private final String testPassword = "password";
    private final int SLEEP_TIMEOUT_MS = 500;

    @Mock
    private IWiFiPasswordSocketClient mockWiFiPasswordSocketClient;
    @Mock
    private IWiFiPasswordChangeListener mockWiFiPasswordChangeListener;

    @Mock
    private INetworkBindingProcessor mNetworkBindingProcessor;

    private WiFiPasswordHandler wifiPasswordHandler;

    @Before
    public void setUp() {
        wifiPasswordHandler = new WiFiPasswordHandler(mockWiFiPasswordSocketClient,
                mockWiFiPasswordChangeListener, mNetworkBindingProcessor);
    }

    @Test
    public void obtainsPasswordOnCreate() {
        verifyZeroInteractions(mockWiFiPasswordSocketClient);
    }

    @Test
    public void returnsSavedPassword() {
        when(mockWiFiPasswordSocketClient.sendGetPasswordRequest()).thenReturn(testPassword);

        assertEquals(wifiPasswordHandler.getPassword(), testPassword);
    }

    @Test
    public void updatesPasswordOnSuccessfulSet() {
        final String newPassword = "newPassword";

        when(mockWiFiPasswordSocketClient.sendSetPasswordRequest(newPassword)).thenReturn(true);
        wifiPasswordHandler.setPassword(newPassword);

        assertEquals(wifiPasswordHandler.getPassword(), newPassword);
    }

    @Test
    public void doesNotUpdatePasswordOnFailedSet() {
        final String newPassword = "newPassword";

        when(mockWiFiPasswordSocketClient.sendGetPasswordRequest()).thenReturn(testPassword);
        when(mockWiFiPasswordSocketClient.sendSetPasswordRequest(newPassword)).thenReturn(false);

        wifiPasswordHandler.setPassword(newPassword);

        assertEquals(wifiPasswordHandler.getPassword(), testPassword);
    }

    @Test
    public void callsHandleOnSuccessfulUpdate() {
        final String newPassword = "newPassword";

        when(mockWiFiPasswordSocketClient.sendSetPasswordRequest(newPassword)).thenReturn(true);

        wifiPasswordHandler.setPassword(newPassword);

        verify(mockWiFiPasswordChangeListener, times(1))
                .onPasswordChanged(newPassword);
    }

    @Test
    public void setShortPassword() {
        final String shortPassword = "0123456"; //less than 8 bytes

        final boolean result = wifiPasswordHandler.setPassword(shortPassword);

        verify(mockWiFiPasswordSocketClient, times(0)).sendSetPasswordRequest(shortPassword);
        verify(mockWiFiPasswordChangeListener, times(0)).onPasswordChanged(shortPassword);
        Assert.assertFalse(result);
    }

    @Test
    public void setLongPassword() {
        final String longPassword = "0123456789" +
                "0123456789" +
                "0123456789" +
                "0123456789" +
                "0123456789" +
                "0123456789" +
                "012345"; //longer than 63 bytes

        final boolean result = wifiPasswordHandler.setPassword(longPassword);

        verify(mockWiFiPasswordSocketClient, times(0)).sendSetPasswordRequest(longPassword);
        verify(mockWiFiPasswordChangeListener, times(0)).onPasswordChanged(longPassword);
        Assert.assertFalse(result);
    }

    @Test
    public void setEmptyPassword() {
        final String emptyPassword = "";

        final boolean result = wifiPasswordHandler.setPassword(emptyPassword);

        verify(mockWiFiPasswordSocketClient, times(0)).sendSetPasswordRequest(emptyPassword);
        verify(mockWiFiPasswordChangeListener, times(0)).onPasswordChanged(emptyPassword);
        Assert.assertFalse(result);
    }

    @Test
    public void setCorrectLengthPassword() {
        final String correctPassword = "012345678901";

        when(mockWiFiPasswordSocketClient.sendSetPasswordRequest(correctPassword)).thenReturn(true);

        final boolean result = wifiPasswordHandler.setPassword(correctPassword);

        verify(mockWiFiPasswordSocketClient, times(1)).sendSetPasswordRequest(correctPassword);
        verify(mockWiFiPasswordChangeListener, times(1)).onPasswordChanged(correctPassword);
        Assert.assertTrue(result);
    }

    @Test
    public void setPasswordLock() throws InterruptedException {
        //emulate tryLock() false result on the second call
        Answer<Boolean> answer = invocation -> {
            Thread.sleep(SLEEP_TIMEOUT_MS);
            return true;
        };

        when(mockWiFiPasswordSocketClient.sendSetPasswordRequest(testPassword)).thenAnswer(answer);

        TestThread firstThread = new TestThread();
        TestThread secondThread = new TestThread();
        firstThread.start();
        secondThread.start();
        firstThread.join();
        secondThread.join();

        //As we can't guarantee which thread will start first, we can't check the result of
        //setPassword() method. Therefore, we check that only one thread will send request
        verify(mockWiFiPasswordSocketClient, times(1))
                .sendSetPasswordRequest(testPassword);
        verify(mockWiFiPasswordChangeListener, times(1))
                .onPasswordChanged(testPassword);
    }

    public class TestThread extends Thread {
        @Override
        public void run() {
            wifiPasswordHandler.setPassword(testPassword);
        }
    }

    @Test
    public void testGetWifiPasswordHandlerEnabled() {
        IWiFiPasswordChangeListener listener = mock(IWiFiPasswordChangeListener.class);
        WiFiPasswordHandling handling = new WiFiPasswordHandling(listener, true,
                EArchitectureType.ATL_MI, mNetworkBindingProcessor);
        IWiFiPasswordHandler handler = handling.getWiFiPasswordHandler();
        assertTrue(handler instanceof WiFiPasswordHandler);
    }

    @Test
    public void testGetWifiPasswordHandlerEnabledAtlHi() {
        IWiFiPasswordChangeListener listener = mock(IWiFiPasswordChangeListener.class);
        WiFiPasswordHandling handling = new WiFiPasswordHandling(listener, true,
                EArchitectureType.ATL_HI, mNetworkBindingProcessor);
        IWiFiPasswordHandler handler = handling.getWiFiPasswordHandler();
        assertTrue(handler instanceof WiFiPasswordHandler);
    }

    @Test
    public void testGetWifiPasswordHandlerDisabled() {
        IWiFiPasswordChangeListener listener = mock(IWiFiPasswordChangeListener.class);
        WiFiPasswordHandling handling = new WiFiPasswordHandling(listener, false,
                EArchitectureType.ATL_MI, mNetworkBindingProcessor);
        IWiFiPasswordHandler handler = handling.getWiFiPasswordHandler();
        assertTrue(handler instanceof WiFiDisabledPasswordHandler);
    }
}

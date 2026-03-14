/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WiFiPasswordSocketClientTest {
    private final String testPassword = "password";

    @Mock
    private ISocketAdapter mockSocketAdapter;

    private WiFiPasswordSocketClient wifiPasswordSocketClient;

    @Before
    public void init() {
        wifiPasswordSocketClient = new WiFiPasswordSocketClient(mockSocketAdapter);
    }

    @Test
    public void getPasswordRequestUnsuccessfulConnect() {
        when(mockSocketAdapter.connect()).thenReturn(false);

        verify(mockSocketAdapter, times(0)).writeBytes(any());
        verify(mockSocketAdapter, times(0)).readBytes();
        verify(mockSocketAdapter, times(0)).disconnect();

        assertNull(wifiPasswordSocketClient.sendGetPasswordRequest());
    }

    @Test
    public void getPasswordSuccessful() {
        final byte[] getPasswordPacket = new byte[]{0x00, 0x00, 0x00, 0x00, 0x00};

        when(mockSocketAdapter.connect()).thenReturn(true);
        when(mockSocketAdapter.readBytes()).thenReturn(new byte[0]);


        wifiPasswordSocketClient.sendGetPasswordRequest();

        verify(mockSocketAdapter, times(1)).writeBytes(getPasswordPacket);
        verify(mockSocketAdapter, times(1)).readBytes();
        verify(mockSocketAdapter, times(1)).disconnect();
    }

    @Test
    public void setPasswordTooLong() {
        final String longPassword = String.join("_", Collections.nCopies(100, testPassword));

        assertFalse(wifiPasswordSocketClient.sendSetPasswordRequest(longPassword));
    }

    @Test
    public void setPasswordSuccessful() {
        final byte[] expectedPacket = new byte[]{0x00, 0x00, 0x00, 0x00, 0x02, 0x08,
                0x70, 0x61, 0x73, 0x73, 0x77, 0x6F, 0x72, 0x64};

        when(mockSocketAdapter.connect()).thenReturn(true);
        when(mockSocketAdapter.readBytes()).thenReturn(new byte[0]);

        assertFalse(wifiPasswordSocketClient.sendSetPasswordRequest(testPassword));

        verify(mockSocketAdapter, times(1)).writeBytes(expectedPacket);
        verify(mockSocketAdapter, times(1)).readBytes();
        verify(mockSocketAdapter, times(1)).disconnect();

    }

}

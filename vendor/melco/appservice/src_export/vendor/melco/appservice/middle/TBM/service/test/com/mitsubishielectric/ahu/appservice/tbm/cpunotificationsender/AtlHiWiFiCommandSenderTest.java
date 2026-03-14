/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@RunWith(MockitoJUnitRunner.class)
public final class AtlHiWiFiCommandSenderTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private IWiFiCommandSender mWiFiCommandSender;

    @Before
    public void setUp() {
        mWiFiCommandSender = new AtlHiWiFiCommandSender(mIpcManagerAdapterMock);
    }

    @Test(expected = NullPointerException.class)
    public void testNullPointerException() {
        new AtlMiWiFiCommandSender(null);
    }

    @Test
    public void testAtlHiSetOn() {
        mWiFiCommandSender.setWifiOnOff(true);
        try {
            verify(mIpcManagerAdapterMock, times(1)).notifyWiFiOnOff(true);
            verify(mIpcManagerAdapterMock, times(0)).notifyWiFiOnOff(false);
            verifyNoMoreInteractions(mIpcManagerAdapterMock);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testAtlHiSetOnWithException() throws RemoteException {
        final boolean wifiStatus = true;

        doThrow(new RemoteException("error")).when(
                mIpcManagerAdapterMock).notifyWiFiOnOff(wifiStatus);


        assertFalse(mWiFiCommandSender.setWifiOnOff(wifiStatus));
    }

    @Test
    public void testAtlHiSetOff() {
        mWiFiCommandSender.setWifiOnOff(false);
        try {
            verify(mIpcManagerAdapterMock, times(1)).notifyWiFiOnOff(false);
            verify(mIpcManagerAdapterMock, times(0)).notifyWiFiOnOff(true);
            verifyNoMoreInteractions(mIpcManagerAdapterMock);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testAtlHiSetOffWithException() throws RemoteException {
        final boolean wifiStatus = false;

        doThrow(new RemoteException("error")).when(
                mIpcManagerAdapterMock).notifyWiFiOnOff(wifiStatus);


        assertFalse(mWiFiCommandSender.setWifiOnOff(wifiStatus));
    }
}

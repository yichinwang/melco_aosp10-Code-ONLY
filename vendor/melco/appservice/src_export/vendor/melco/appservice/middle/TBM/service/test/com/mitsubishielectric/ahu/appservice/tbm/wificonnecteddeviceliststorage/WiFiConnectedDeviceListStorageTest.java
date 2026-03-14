/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wificonnecteddeviceliststorage;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaDeviceListChange;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WiFiConnectedDeviceListStorageTest {


    private IFcaDeviceListChange mListener1 = mock(IFcaDeviceListChange.class);
    private IFcaDeviceListChange mListener2 = mock(IFcaDeviceListChange.class);

    @Mock
    private RemoteCallbackList<IFcaDeviceListChange> mRemoteList;

    private final String[] mDeviceList = new String[]{"dev-1, dev2"};
    private WiFiConnectedDeviceListStorage mListStorage;

    @Before
    public void setUp() throws Exception {
        mListStorage = new WiFiConnectedDeviceListStorage(mRemoteList);
    }

    @Test
    public void getWifiConnectedDeviceListOnStart() {
        assertArrayEquals(mListStorage.getWifiConnectedDeviceList(), new String[]{});
    }

    @Test
    public void getWifiConnectedDeviceListAfterUpdate() {
        mListStorage.onDeviceListChanged(mDeviceList);
        assertArrayEquals(mListStorage.getWifiConnectedDeviceList(), mDeviceList);
    }


    @Test
    public void subscribeWithoutUpdate() throws RemoteException {
        mListStorage.subscribe(mListener1);
        mListStorage.subscribe(mListener2);

        verify(mListener1, times(1)).onDeviceListChanged(new String[]{});
        verify(mListener2, times(1)).onDeviceListChanged(new String[]{});
    }

    @Test
    public void subscribeWithUpdate() throws RemoteException {
        mListStorage.onDeviceListChanged(mDeviceList);
        mListStorage.subscribe(mListener1);
        mListStorage.subscribe(mListener2);

        verify(mListener1, times(1)).onDeviceListChanged(mDeviceList);
        verify(mListener2, times(1)).onDeviceListChanged(mDeviceList);
    }

    @Test
    public void unsubscribe() throws RemoteException {
        mListStorage.subscribe(mListener1);
        mListStorage.subscribe(mListener2);

        mListStorage.unsubscribe(mListener1);
        mListStorage.unsubscribe(mListener2);

        verify(mListener1, times(1)).onDeviceListChanged(new String[]{});
        verify(mListener2, times(1)).onDeviceListChanged(new String[]{});

        verifyNoMoreInteractions(mListener1);
        verifyNoMoreInteractions(mListener2);
    }

    @Test
    public void onDeviceListChanged() throws RemoteException {
        final int listSize = 2;

        when(mRemoteList.beginBroadcast()).thenReturn(listSize);
        when(mRemoteList.getBroadcastItem(0)).thenReturn(mListener1);
        when(mRemoteList.getBroadcastItem(1)).thenReturn(mListener2);

        mListStorage.onDeviceListChanged(mDeviceList);

        verify(mListener1, times(1)).onDeviceListChanged(mDeviceList);
        verify(mListener2, times(1)).onDeviceListChanged(mDeviceList);
    }

    @Test
    public void testSubscriptionNullListeners() {
        Assert.assertFalse(mListStorage.subscribe(null));
        Assert.assertFalse(mListStorage.unsubscribe(null));
    }
}
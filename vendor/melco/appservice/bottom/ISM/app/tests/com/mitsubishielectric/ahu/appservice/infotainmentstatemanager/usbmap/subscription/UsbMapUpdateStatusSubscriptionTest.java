/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IUsbMapUpdateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class UsbMapUpdateStatusSubscriptionTest {

    private static final EUsbMapUpdate DEFAULT_STATUS = EUsbMapUpdate.NOT_AVAILABLE;

    private IUsbMapUpdateListener mListenerMock = mock(IUsbMapUpdateListener.class);
    private RemoteCallbackList<IUsbMapUpdateListener> mListeners = mock(RemoteCallbackList.class);

    private UsbMapUpdateStatusSubscription mSubscriptions;

    public UsbMapUpdateStatusSubscriptionTest() {
        mockStatic(MLog.class);
        mSubscriptions = new UsbMapUpdateStatusSubscription(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new UsbMapUpdateStatusSubscription(null);
    }

    @Test
    public void onUsbMapRequestStatusChanged() throws RemoteException {
        final EUsbMapUpdate status = EUsbMapUpdate.AVAILABLE;

        final int listenersSize = 1;
        final int listenerIdx = 0;

        when(mListeners.beginBroadcast()).thenReturn(listenersSize);
        when(mListeners.getBroadcastItem(listenerIdx)).thenReturn(mListenerMock);

        mSubscriptions.onUsbMapRequestStatusChanged(status);

        verify(mListenerMock, times(1)).onUsbMapChanged(status);
    }

    @Test
    public void onUsbMapRequestStatusChangedWithException() throws RemoteException {
        IUsbMapUpdateListener badListener = mock(IUsbMapUpdateListener.class);

        final EUsbMapUpdate status = EUsbMapUpdate.AVAILABLE;

        final int listenersSize = 2;
        final int listenerBadIdx = 0;
        final int listenerGoodIdx = 1;

        when(mListeners.beginBroadcast()).thenReturn(listenersSize);
        when(mListeners.getBroadcastItem(listenerBadIdx)).thenReturn(badListener);
        when(mListeners.getBroadcastItem(listenerGoodIdx)).thenReturn(mListenerMock);
        doThrow(new RemoteException("SomeMsg")).when(badListener).onUsbMapChanged(any());

        mSubscriptions.onUsbMapRequestStatusChanged(status);

        verify(badListener, times(1)).onUsbMapChanged(status);
        verify(mListenerMock, times(1)).onUsbMapChanged(status);
    }

    @Test
    public void getUsbMapStatusDefault() {
        assertEquals(DEFAULT_STATUS, mSubscriptions.getUsbMapStatus());
    }

    @Test
    public void getUsbMapStatus() {
        final EUsbMapUpdate state = EUsbMapUpdate.AVAILABLE;

        mSubscriptions.onUsbMapRequestStatusChanged(state);
        assertEquals(state, mSubscriptions.getUsbMapStatus());
    }

    @Test
    public void subscribeUsbMapUpdateStatus() throws RemoteException {
        mSubscriptions.subscribeUsbMapUpdateStatus(mListenerMock);

        verify(mListeners, times(1)).register(mListenerMock);
        verify(mListenerMock, times(1)).onUsbMapChanged(DEFAULT_STATUS);
    }

    @Test
    public void subscribeUsbMapUpdateNewStatus() throws RemoteException {
        mSubscriptions.subscribeUsbMapUpdateStatusWoNotification(mListenerMock);

        verify(mListeners, times(1)).register(mListenerMock);
        verify(mListenerMock, times(0)).onUsbMapChanged(any(EUsbMapUpdate.class));
    }

    @Test
    public void subscribeUsbMapUpdateStatusWithNull() throws RemoteException {
        mSubscriptions.subscribeUsbMapUpdateStatus(null);

        verify(mListeners, never()).register(any());
    }

    @Test
    public void subscribeUsbMapUpdateNewStatusWithNull() throws RemoteException {
        mSubscriptions.subscribeUsbMapUpdateStatusWoNotification(null);

        verify(mListeners, never()).register(any());
    }

    @Test
    public void unsubscribeUsbMapUpdateStatus() {
        mSubscriptions.unsubscribeUsbMapUpdateStatus(mListenerMock);
        verify(mListeners, times(1)).unregister(mListenerMock);
    }

    @Test
    public void unsubscribeUsbMapUpdateStatusWithNull() {
        mSubscriptions.unsubscribeUsbMapUpdateStatus(null);
        verify(mListeners, never()).unregister(any());
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFullHmiDisplayStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FullHmiDisplayStatusSubscriptionTest {
    @Mock private IFullHmiDisplayStatusListener mListener1Mock;

    @Mock private IFullHmiDisplayStatusListener mListener2Mock;

    @Mock private RemoteCallbackList<IFullHmiDisplayStatusListener> mRemoteCallbackMock;
    private FullHmiDisplayStatusSubscription mFullHmiDisplaySubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        mFullHmiDisplaySubscription = new FullHmiDisplayStatusSubscription(mRemoteCallbackMock);
    }

    @Test
    public void subscriptionAndFirstNotification() throws RemoteException {
        mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatus(null);
        mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatus(mListener1Mock);
        mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatus(mListener2Mock);

        verify(mRemoteCallbackMock, never()).register(null);
        verify(mRemoteCallbackMock, times(1)).register(mListener1Mock);
        verify(mRemoteCallbackMock, times(1)).register(mListener2Mock);

        verify(mListener1Mock, times(1)).fullHmiDisplayed(false);
        verify(mListener2Mock, times(1)).fullHmiDisplayed(false);
    }

    @Test
    public void subscriptionWithoutNotification() throws RemoteException {
        mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatusWoNotification(null);
        mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatusWoNotification(mListener1Mock);
        mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatusWoNotification(mListener2Mock);

        verify(mRemoteCallbackMock, never()).register(null);
        verify(mRemoteCallbackMock, times(1)).register(mListener1Mock);
        verify(mRemoteCallbackMock, times(1)).register(mListener2Mock);

        verify(mListener1Mock, never()).fullHmiDisplayed(false);
        verify(mListener2Mock, never()).fullHmiDisplayed(false);
    }

    @Test
    public void fullHmiDisplayStatusChangedNotification() throws RemoteException {
        when(mRemoteCallbackMock.beginBroadcast()).thenReturn(2);
        when(mRemoteCallbackMock.getBroadcastItem(0)).thenReturn(mListener1Mock);
        when(mRemoteCallbackMock.getBroadcastItem(1)).thenReturn(mListener2Mock);

        mFullHmiDisplaySubscription.fullHmiDisplayStatusChanged(true);

        verify(mListener1Mock, times(1)).fullHmiDisplayed(true);
        verify(mListener2Mock, times(1)).fullHmiDisplayed(true);

        verify(mRemoteCallbackMock, times(1)).beginBroadcast();
        verify(mRemoteCallbackMock, times(1)).finishBroadcast();
    }

    @Test
    public void unsubscriptionFromFullHmiDisplayStatus() {
        mFullHmiDisplaySubscription.unsubscribeFullHmiDisplayStatus(null);
        mFullHmiDisplaySubscription.unsubscribeFullHmiDisplayStatus(mListener1Mock);
        mFullHmiDisplaySubscription.unsubscribeFullHmiDisplayStatus(mListener2Mock);

        verify(mRemoteCallbackMock, never()).unregister(null);
        verify(mRemoteCallbackMock, times(1)).unregister(mListener1Mock);
        verify(mRemoteCallbackMock, times(1)).unregister(mListener2Mock);

        mFullHmiDisplaySubscription.fullHmiDisplayStatusChanged(true);
        verifyNoMoreInteractions(mListener1Mock);
        verifyNoMoreInteractions(mListener1Mock);
    }

    @Test
    public void getFullHmiDisplayStatusTest() {
        mFullHmiDisplaySubscription.fullHmiDisplayStatusChanged(true);
        Assert.assertEquals(mFullHmiDisplaySubscription.getFullHmiDisplayStatus(), true);

        mFullHmiDisplaySubscription.fullHmiDisplayStatusChanged(false);
        Assert.assertEquals(mFullHmiDisplaySubscription.getFullHmiDisplayStatus(), false);
    }

    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        doThrow(new RemoteException()).when(mListener1Mock).fullHmiDisplayed(false);
        mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatus(mListener1Mock);
        mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatus(mListener2Mock);
        verify(mListener1Mock).fullHmiDisplayed(false);
        verify(mListener2Mock).fullHmiDisplayed(false);
    }
}

/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IIsmServiceAvailabilityListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class IsmAvailabilitySubscriptionTest {
    @Mock private IIsmServiceAvailabilityListener mListener1Mock;

    @Mock private IIsmServiceAvailabilityListener mListener2Mock;

    @Mock private RemoteCallbackList<IIsmServiceAvailabilityListener> mRemoteCallbackMock;
    private IsmAvailabilitySubscription mIsmAvailabilitySubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        mIsmAvailabilitySubscription = new IsmAvailabilitySubscription(mRemoteCallbackMock);
    }

    @Test
    public void subscriptionAndFirstNotification() throws RemoteException {
        mIsmAvailabilitySubscription.subscribeIsmServiceAvailability(null);
        mIsmAvailabilitySubscription.subscribeIsmServiceAvailability(mListener1Mock);
        mIsmAvailabilitySubscription.subscribeIsmServiceAvailability(mListener2Mock);

        verify(mRemoteCallbackMock, never()).register(null);
        verify(mRemoteCallbackMock, times(1)).register(mListener1Mock);
        verify(mRemoteCallbackMock, times(1)).register(mListener2Mock);

        verify(mListener1Mock, times(1)).onIsmServiceAvailabilityChanged(true);
        verify(mListener2Mock, times(1)).onIsmServiceAvailabilityChanged(true);
    }

    @Test
    public void onIsmAvailabilityChangedNotification() throws RemoteException {
        when(mRemoteCallbackMock.beginBroadcast()).thenReturn(2);
        when(mRemoteCallbackMock.getBroadcastItem(0)).thenReturn(mListener1Mock);
        when(mRemoteCallbackMock.getBroadcastItem(1)).thenReturn(mListener2Mock);

        mIsmAvailabilitySubscription.onIsmAvailabilityChanged(false);

        verify(mListener1Mock, times(1)).onIsmServiceAvailabilityChanged(false);
        verify(mListener2Mock, times(1)).onIsmServiceAvailabilityChanged(false);

        verify(mRemoteCallbackMock, times(1)).beginBroadcast();
        verify(mRemoteCallbackMock, times(1)).finishBroadcast();
    }

    @Test
    public void unsubscriptionFromIsmAvalability() {
        mIsmAvailabilitySubscription.unsubscribeIsmServiceAvailability(null);
        mIsmAvailabilitySubscription.unsubscribeIsmServiceAvailability(mListener1Mock);
        mIsmAvailabilitySubscription.unsubscribeIsmServiceAvailability(mListener2Mock);

        verify(mRemoteCallbackMock, never()).unregister(null);
        verify(mRemoteCallbackMock, times(1)).unregister(mListener1Mock);
        verify(mRemoteCallbackMock, times(1)).unregister(mListener2Mock);

        mIsmAvailabilitySubscription.onIsmAvailabilityChanged(false);
        verifyNoMoreInteractions(mListener1Mock);
        verifyNoMoreInteractions(mListener1Mock);
    }

    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        doThrow(new RemoteException()).when(mListener1Mock).onIsmServiceAvailabilityChanged(true);
        mIsmAvailabilitySubscription.subscribeIsmServiceAvailability(mListener1Mock);
        mIsmAvailabilitySubscription.subscribeIsmServiceAvailability(mListener2Mock);
        verify(mListener1Mock).onIsmServiceAvailabilityChanged(true);
        verify(mListener2Mock).onIsmServiceAvailabilityChanged(true);
    }
}

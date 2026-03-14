/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.soscallstate;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ISosCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SosCallStateSubscriptionTest {

    @Mock
    private RemoteCallbackList<ISosCallStateChange> mCallbackList;

    @Mock
    private ISosCallStateChange mListener;

    private SosCallStateSubscription mSubscription;

    @Before
    public void setUp() {
        mSubscription = new SosCallStateSubscription(mCallbackList);
    }

    @Test
    public void testSubscribeListenerIsNull() {
        Assert.assertFalse(mSubscription.subscribe(null));
    }

    @Test
    public void testSubscribeRemoteSubscriptionFailed() {
        Mockito.when(mCallbackList.register(mListener)).thenReturn(false);
        Assert.assertFalse(mSubscription.subscribe(mListener));
        Mockito.verifyZeroInteractions(mListener);
    }

    @Test
    public void testSubscribeRemoteSubscriptionSuccessful() throws RemoteException {
        Mockito.when(mCallbackList.register(mListener)).thenReturn(true);
        Assert.assertTrue(mSubscription.subscribe(mListener));
        Mockito.verify(mListener).onSosCallStatusChanged(
                SOSCallType.TYPE_SOSCALL_SNA, SOSCallStatus.STATE_SOSCALL_SNA);
        Mockito.verifyNoMoreInteractions(mListener);
    }

    @Test
    public void testUnsubscribeListenerIsNull() {
        Assert.assertFalse(mSubscription.unsubscribe(null));
    }

    @Test
    public void testSubscribeRemoteUnsubscriptionFailed() {
        Mockito.when(mCallbackList.unregister(mListener)).thenReturn(false);
        Assert.assertFalse(mSubscription.unsubscribe(mListener));
    }

    @Test
    public void testSubscribeRemoteUnsubscriptionSuccessful() {
        Mockito.when(mCallbackList.unregister(mListener)).thenReturn(true);
        Assert.assertTrue(mSubscription.unsubscribe(mListener));
    }

    @Test
    public void testListenersNotification() throws RemoteException {
        Mockito.when(mCallbackList.beginBroadcast()).thenReturn(1);
        Mockito.when(mCallbackList.getBroadcastItem(0)).thenReturn(mListener);
        Mockito.doThrow(RemoteException.class).when(mListener).onSosCallStatusChanged(
                Mockito.any(SOSCallType.class), Mockito.any(SOSCallStatus.class));

        SOSCallType expectedType = SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL;
        SOSCallStatus expectedStatus = SOSCallStatus.STATE_SOSCALL_STARTING_SOS_1_PHASE;
        mSubscription.onSosCallStateChanged(expectedType, expectedStatus);

        Assert.assertEquals(expectedType, mSubscription.getSosCallType());
        Assert.assertEquals(expectedStatus, mSubscription.getSosCallStatus());
        Mockito.verify(mListener).onSosCallStatusChanged(expectedType, expectedStatus);
        Mockito.verifyNoMoreInteractions(mListener);
    }
}

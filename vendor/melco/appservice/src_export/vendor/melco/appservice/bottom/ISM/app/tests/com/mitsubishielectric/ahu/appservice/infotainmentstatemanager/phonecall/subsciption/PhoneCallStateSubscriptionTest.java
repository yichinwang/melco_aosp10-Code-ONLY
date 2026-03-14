/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.subsciption;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PhoneCallStateSubscriptionTest {

    @Mock RemoteCallbackList<IPhoneCallStateListener> remoteCallbackListMock;

    @Mock IPhoneCallStateListener iPhoneCallStateListener1;

    @Mock IPhoneCallStateListener iPhoneCallStateListener2;

    PhoneCallStateSubscription callStateSubscriptionUnderTest;

    ArrayList<EPhoneCallState> ePhoneCallStates;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        ePhoneCallStates = new ArrayList<>();
        ePhoneCallStates.add(EPhoneCallState.ACTIVE);
        ePhoneCallStates.add(EPhoneCallState.NOT_ACTIVE);
        ePhoneCallStates.add(EPhoneCallState.UNKNOWN);
        callStateSubscriptionUnderTest = new PhoneCallStateSubscription(remoteCallbackListMock);
        when(remoteCallbackListMock.beginBroadcast()).thenReturn(2);
        when(remoteCallbackListMock.getBroadcastItem(0)).thenReturn(iPhoneCallStateListener1);
        when(remoteCallbackListMock.getBroadcastItem(1)).thenReturn(iPhoneCallStateListener2);
    }

    @Test
    public void getPhoneCallState() {
        Assert.assertEquals(
                callStateSubscriptionUnderTest.getPhoneCallState(), EPhoneCallState.UNKNOWN);
    }

    @Test
    public void onPhoneCallStateChanged() throws RemoteException {
        callStateSubscriptionUnderTest.onPhoneCallStateChanged(EPhoneCallState.UNKNOWN);
        for (EPhoneCallState e : ePhoneCallStates) {
            callStateSubscriptionUnderTest.onPhoneCallStateChanged(e);
        }
        verify(remoteCallbackListMock, times(ePhoneCallStates.size())).beginBroadcast();
        verify(remoteCallbackListMock, times(ePhoneCallStates.size())).finishBroadcast();
        verify(remoteCallbackListMock, times(ePhoneCallStates.size())).getBroadcastItem(0);
        verify(remoteCallbackListMock, times(ePhoneCallStates.size())).getBroadcastItem(1);
        verify(iPhoneCallStateListener1, times(1)).onPhoneCallStateChanged(EPhoneCallState.UNKNOWN);
        verify(iPhoneCallStateListener1, times(1)).onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        verify(iPhoneCallStateListener1, times(1))
                .onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);
    }

    @Test
    public void subscribePhoneCallState() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(iPhoneCallStateListener1)
                .onPhoneCallStateChanged(any(EPhoneCallState.class));
        callStateSubscriptionUnderTest.subscribePhoneCallState(null);
        callStateSubscriptionUnderTest.subscribePhoneCallState(iPhoneCallStateListener1);
        callStateSubscriptionUnderTest.subscribePhoneCallState(iPhoneCallStateListener2);

        verify(remoteCallbackListMock, never()).register(null);
        verify(remoteCallbackListMock, times(1)).register(iPhoneCallStateListener1);
        verify(remoteCallbackListMock, times(1)).register(iPhoneCallStateListener2);
        verify(iPhoneCallStateListener1, times(1))
                .onPhoneCallStateChanged(callStateSubscriptionUnderTest.getPhoneCallState());
        verify(iPhoneCallStateListener2, times(1))
                .onPhoneCallStateChanged(callStateSubscriptionUnderTest.getPhoneCallState());
    }

    @Test
    public void subscribePhoneCallNewState() throws RemoteException {
        callStateSubscriptionUnderTest.subscribePhoneCallStateWoNotification(null);
        callStateSubscriptionUnderTest.subscribePhoneCallStateWoNotification(
                iPhoneCallStateListener1);
        callStateSubscriptionUnderTest.subscribePhoneCallStateWoNotification(
                iPhoneCallStateListener2);

        verify(remoteCallbackListMock, never()).register(null);
        verify(remoteCallbackListMock, times(1)).register(iPhoneCallStateListener1);
        verify(remoteCallbackListMock, times(1)).register(iPhoneCallStateListener2);
        verify(iPhoneCallStateListener1, never())
                .onPhoneCallStateChanged(callStateSubscriptionUnderTest.getPhoneCallState());
        verify(iPhoneCallStateListener2, never())
                .onPhoneCallStateChanged(callStateSubscriptionUnderTest.getPhoneCallState());
    }

    @Test
    public void unsubscribePhoneCallState() {
        callStateSubscriptionUnderTest.unsubscribePhoneCallState(null);
        callStateSubscriptionUnderTest.unsubscribePhoneCallState(iPhoneCallStateListener1);
        callStateSubscriptionUnderTest.unsubscribePhoneCallState(iPhoneCallStateListener2);

        verify(remoteCallbackListMock, never()).unregister(null);
        verify(remoteCallbackListMock, times(1)).unregister(iPhoneCallStateListener1);
        verify(remoteCallbackListMock, times(1)).unregister(iPhoneCallStateListener2);
    }
}

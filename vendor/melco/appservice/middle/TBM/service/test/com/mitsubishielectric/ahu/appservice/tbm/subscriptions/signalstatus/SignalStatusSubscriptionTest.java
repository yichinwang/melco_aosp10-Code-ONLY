/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus;

import android.os.IInterface;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSignalStatusChange;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class SignalStatusSubscriptionTest {

    private MockList mCallbackList;
    private SignalStatusSubsctiption mSubscription;

    @Before
    public void setUp() {
         mCallbackList = new MockList();
         mSubscription = new SignalStatusSubsctiption(mCallbackList);
    }

    @Test
    public void testSubscriptionMechanism() {
        MockListener listener = new MockListener();
        mSubscription.subscribe(listener);
        Assert.assertEquals(1, mCallbackList.getRegisteredCallbackCount());
        Assert.assertEquals(ELTEStatus.STATE_LTE_UNKNOWN, listener.getLteStatus());
        Assert.assertEquals(ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA, listener.getSignalStrength());

        mSubscription.subscribe(null);
        Assert.assertEquals(1, mCallbackList.getRegisteredCallbackCount());

        mSubscription.unsubscribe(null);
        Assert.assertEquals(1, mCallbackList.getRegisteredCallbackCount());

        mSubscription.unsubscribe(listener);
        Assert.assertEquals(0, mCallbackList.getRegisteredCallbackCount());
    }

    @Test
    public void testSubscriptionRemoteException() throws RemoteException {
        IFcaSignalStatusChange listener = Mockito.mock(IFcaSignalStatusChange.class);
        Mockito.doThrow(RemoteException.class).when(listener).onLTEStatusChanged(Mockito.any());
        Mockito.doThrow(RemoteException.class).when(listener).onSigStatChanged(Mockito.any());

        mSubscription.subscribe(listener);
        Assert.assertEquals(1, mCallbackList.getRegisteredCallbackCount());
        Mockito.verify(listener, Mockito.times(1))
                .onSigStatChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA);
        Mockito.verify(listener, Mockito.times(1))
                .onLTEStatusChanged(ELTEStatus.STATE_LTE_UNKNOWN);
    }

    @Test
    public void testOnLteStatus() {
        MockListener listener = new MockListener();
        mSubscription.subscribe(listener);
        mSubscription.onLteStatusChanged(ELTEStatus.STATE_LTE_3G);
        Assert.assertEquals(ELTEStatus.STATE_LTE_3G, listener.getLteStatus());

        mSubscription.onLteStatusChanged(null);
        Assert.assertEquals(ELTEStatus.STATE_LTE_3G, listener.getLteStatus());
    }

    @Test
    public void testOnSignalStrengthChanged() {
        MockListener listener = new MockListener();
        mSubscription.subscribe(listener);
        mSubscription.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3);
        Assert.assertEquals(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3, listener.getSignalStrength());

        mSubscription.onSignalStrengthChanged(null);
        Assert.assertEquals(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3, listener.getSignalStrength());
    }

    @Test
    public void testNotificationWithEmptyListenerList() {
        RemoteCallbackList callbackList = Mockito.mock(RemoteCallbackList.class);
        mSubscription = new SignalStatusSubsctiption(callbackList);
        mSubscription.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3);
        Mockito.verify(callbackList, Mockito.times(0)).getBroadcastItem(Mockito.anyInt());
    }

    @Test
    public void testNotificationWithRemoteException() throws RemoteException {
        IFcaSignalStatusChange listener = Mockito.mock(IFcaSignalStatusChange.class);
        Mockito.doThrow(RemoteException.class).when(listener).onLTEStatusChanged(Mockito.any());
        Mockito.doThrow(RemoteException.class).when(listener).onSigStatChanged(Mockito.any());

        mSubscription.subscribe(listener);
        mSubscription.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3);
        mSubscription.onLteStatusChanged(ELTEStatus.STATE_LTE_4G);
        Mockito.verify(listener, Mockito.times(1))
                .onSigStatChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3);
        Assert.assertEquals(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3,
                mSubscription.getSignalStrengthStatus());
        Assert.assertEquals(ELTEStatus.STATE_LTE_4G, mSubscription.getLteStatus());
        Assert.assertEquals(1, mCallbackList.getRegisteredCallbackCount());
    }

    private static class MockList extends RemoteCallbackList {

        private List<IInterface> mInterfaces = new ArrayList<>();

        @Override
        public boolean register(IInterface callback) {
            return mInterfaces.add(callback);
        }

        @Override
        public boolean unregister(IInterface callback) {
            return mInterfaces.remove(callback);
        }

        @Override
        public int getRegisteredCallbackCount() {
            return mInterfaces.size();
        }

        @Override
        public int beginBroadcast() {
            return getRegisteredCallbackCount();
        }

        @Override
        public void finishBroadcast() {
            // NOP
        }

        @Override
        public IInterface getBroadcastItem(int index) {
            return mInterfaces.get(index);
        }
    }

    private static class MockListener extends IFcaSignalStatusChange.Stub {

        private ELTEStatus mLteStatus;
        private ESignalStrength mSignalStrength;

        @Override
        public void onLTEStatusChanged(ELTEStatus status) {
            mLteStatus = status;
        }

        @Override
        public void onSigStatChanged(ESignalStrength status) {
            mSignalStrength = status;
        }

        ELTEStatus getLteStatus() {
            return mLteStatus;
        }

        ESignalStrength getSignalStrength() {
            return mSignalStrength;
        }
    }
}

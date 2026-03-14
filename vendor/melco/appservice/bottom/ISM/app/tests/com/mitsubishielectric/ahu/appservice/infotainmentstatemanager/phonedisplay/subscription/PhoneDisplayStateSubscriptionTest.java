package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.subscription;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneDisplayStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PhoneDisplayStateSubscriptionTest {
    private final RemoteCallbackList<IPhoneDisplayStateListener> mCallbackList =
            (RemoteCallbackList<IPhoneDisplayStateListener>) mock(RemoteCallbackList.class);
    private final PhoneDisplayStateSubscription mPhoneDisplayStateSubscription =
            new PhoneDisplayStateSubscription(mCallbackList);

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void onPhoneDisplayStateChangedSameState() {
        mPhoneDisplayStateSubscription.onPhoneDisplayStateChanged(EPhoneDisplayState.UNKNOWN);
        verify(mCallbackList, times(0)).beginBroadcast();
        verify(mCallbackList, times(0)).getBroadcastItem(anyInt());
        verify(mCallbackList, times(0)).finishBroadcast();
    }

    @Test
    public void onPhoneDisplayStateChangedNewState() {
        for (EPhoneDisplayState state : EPhoneDisplayState.values()) {
            mPhoneDisplayStateSubscription.onPhoneDisplayStateChanged(state);
        }
        verify(mCallbackList, times(EPhoneDisplayState.values().length)).beginBroadcast();
        verify(mCallbackList, times(0)).getBroadcastItem(anyInt());
        verify(mCallbackList, times(EPhoneDisplayState.values().length)).finishBroadcast();
    }

    @Test
    public void getPhoneDisplayState() {
        assertEquals(
                mPhoneDisplayStateSubscription.getPhoneDisplayState(), EPhoneDisplayState.UNKNOWN);
        for (EPhoneDisplayState state : EPhoneDisplayState.values()) {
            mPhoneDisplayStateSubscription.onPhoneDisplayStateChanged(state);
            assertEquals(mPhoneDisplayStateSubscription.getPhoneDisplayState(), state);
        }
    }

    @Test
    public void subscribePhoneDisplayStateNull() {
        mPhoneDisplayStateSubscription.subscribePhoneDisplayState(null);
        verify(mCallbackList, times(0)).register(any(IPhoneDisplayStateListener.class));
    }

    @Test
    public void subscribePhoneDisplayNewStateNull() {
        mPhoneDisplayStateSubscription.subscribePhoneDisplayStateWoNotification(null);
        verifyZeroInteractions(mCallbackList);
    }

    @Test
    public void subscribePhoneDisplayStateNotNull() throws RemoteException {
        IPhoneDisplayStateListener mockListener = mock(IPhoneDisplayStateListener.class);
        mPhoneDisplayStateSubscription.subscribePhoneDisplayState(mockListener);
        verify(mCallbackList, times(1)).register(any(IPhoneDisplayStateListener.class));
        verify(mockListener, times(1)).onPhoneDisplayStateChanged(EPhoneDisplayState.UNKNOWN);
    }

    @Test
    public void subscribePhoneDisplayNewStateNotNull() throws RemoteException {
        IPhoneDisplayStateListener mockListener = mock(IPhoneDisplayStateListener.class);
        mPhoneDisplayStateSubscription.subscribePhoneDisplayStateWoNotification(mockListener);
        verify(mCallbackList, times(1)).register(any(IPhoneDisplayStateListener.class));
        verify(mockListener, times(0)).onPhoneDisplayStateChanged(any(EPhoneDisplayState.class));
    }

    @Test
    public void unsubscribePhoneDisplayStateNull() {
        mPhoneDisplayStateSubscription.unsubscribePhoneDisplayState(null);
        verify(mCallbackList, times(0)).unregister(any(IPhoneDisplayStateListener.class));
    }

    @Test
    public void unsubscribePhoneDisplayStateNotNull() throws RemoteException {
        IPhoneDisplayStateListener mockListener = mock(IPhoneDisplayStateListener.class);
        mPhoneDisplayStateSubscription.unsubscribePhoneDisplayState(mockListener);
        verify(mCallbackList, times(1)).unregister(any(IPhoneDisplayStateListener.class));
    }

    @Test
    public void notifyAllListeners() throws RemoteException {
        IPhoneDisplayStateListener mockListener1 = mock(IPhoneDisplayStateListener.class);
        IPhoneDisplayStateListener mockListener2 = mock(IPhoneDisplayStateListener.class);

        when(mCallbackList.beginBroadcast()).thenReturn(2);
        when(mCallbackList.getBroadcastItem(0)).thenReturn(mockListener1);
        when(mCallbackList.getBroadcastItem(1)).thenReturn(mockListener2);

        EPhoneDisplayState state = EPhoneDisplayState.SHOW;
        mPhoneDisplayStateSubscription.onPhoneDisplayStateChanged(state);

        verify(mCallbackList, times(1)).beginBroadcast();
        verify(mockListener1, times(1)).onPhoneDisplayStateChanged(state);
        verify(mockListener2, times(1)).onPhoneDisplayStateChanged(state);
        verify(mCallbackList, times(1)).finishBroadcast();
    }

    @Test
    public void subscribeFotaUpdateStateWithNotNullPtrWithRemoteExcept() throws RemoteException {
        IPhoneDisplayStateListener mockListener = mock(IPhoneDisplayStateListener.class);

        doThrow(new RemoteException("Some Err Msg"))
                .when(mockListener)
                .onPhoneDisplayStateChanged(any(EPhoneDisplayState.class));

        mPhoneDisplayStateSubscription.subscribePhoneDisplayState(mockListener);

        verify(mCallbackList, times(1)).register(mockListener);
        verify(mockListener, times(1)).onPhoneDisplayStateChanged(EPhoneDisplayState.UNKNOWN);
    }
}

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.subscription;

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
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFotaUpdateStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FotaUpdateStateSubscriptionTest {

    @Mock private RemoteCallbackList<IFotaUpdateStateListener> mockRemoteCallbackList;

    private FotaUpdateStateSubscription mFotaUpdateStateSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mFotaUpdateStateSubscription = new FotaUpdateStateSubscription(mockRemoteCallbackList);
    }

    @Test
    public void onFotaUpdateStateChangedOnStart() {
        mFotaUpdateStateSubscription.onFotaUpdateStateChanged(EFotaUpdateState.AVAILABLE);

        verify(mockRemoteCallbackList, times(1)).beginBroadcast();
        verify(mockRemoteCallbackList, times(0)).getBroadcastItem(anyInt());
        verify(mockRemoteCallbackList, times(1)).finishBroadcast();
    }

    @Test
    public void getFotaUpdateStateOnStart() {
        assertEquals(mFotaUpdateStateSubscription.getFotaUpdateState(), EFotaUpdateState.UNKNOWN);
    }

    @Test
    public void getFotaUpdateState() {
        for (EFotaUpdateState state : EFotaUpdateState.values()) {
            mFotaUpdateStateSubscription.onFotaUpdateStateChanged(state);
            assertEquals(mFotaUpdateStateSubscription.getFotaUpdateState(), state);
        }
    }

    @Test
    public void subscribeFotaUpdateStateWithNullPtr() {
        mFotaUpdateStateSubscription.subscribeFotaUpdateState(null);

        verify(mockRemoteCallbackList, times(0)).register(any(IFotaUpdateStateListener.class));
    }

    @Test
    public void subscribeFotaUpdateNewStateWithNullPtr() {
        mFotaUpdateStateSubscription.subscribeFotaUpdateStateWoNotification(null);

        verifyZeroInteractions(mockRemoteCallbackList);
    }

    @Test
    public void subscribeFotaUpdateStateWithNotNullPtr() throws RemoteException {
        IFotaUpdateStateListener mockFotaUpdateStateListener = mock(IFotaUpdateStateListener.class);

        mFotaUpdateStateSubscription.subscribeFotaUpdateState(mockFotaUpdateStateListener);

        verify(mockRemoteCallbackList, times(1)).register(mockFotaUpdateStateListener);
        verify(mockFotaUpdateStateListener, times(1))
                .onFotaUpdateStateChanged(EFotaUpdateState.UNKNOWN);
    }

    @Test
    public void subscribeFotaUpdateNewStateWithNotNullPtr() throws RemoteException {
        IFotaUpdateStateListener mockFotaUpdateStateListener = mock(IFotaUpdateStateListener.class);

        mFotaUpdateStateSubscription.subscribeFotaUpdateStateWoNotification(
                mockFotaUpdateStateListener);

        verify(mockRemoteCallbackList, times(1)).register(mockFotaUpdateStateListener);
        verify(mockFotaUpdateStateListener, times(0))
                .onFotaUpdateStateChanged(any(EFotaUpdateState.class));
    }

    @Test
    public void notifyAllListenersAboutSystemStateChange() throws RemoteException {
        IFotaUpdateStateListener mockFotaUpdateStateListener1 =
                mock(IFotaUpdateStateListener.class);
        IFotaUpdateStateListener mockFotaUpdateStateListener2 =
                mock(IFotaUpdateStateListener.class);

        when(mockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mockFotaUpdateStateListener1);
        when(mockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mockFotaUpdateStateListener2);

        EFotaUpdateState state = EFotaUpdateState.AVAILABLE;
        mFotaUpdateStateSubscription.onFotaUpdateStateChanged(state);

        verify(mockRemoteCallbackList, times(1)).beginBroadcast();
        verify(mockFotaUpdateStateListener1, times(1)).onFotaUpdateStateChanged(state);
        verify(mockFotaUpdateStateListener2, times(1)).onFotaUpdateStateChanged(state);
        verify(mockRemoteCallbackList, times(1)).finishBroadcast();
    }

    @Test
    public void subscribeFotaUpdateStateWithNotNullPtrWithRemoteExcept() throws RemoteException {
        IFotaUpdateStateListener mockFotaUpdateStateListener = mock(IFotaUpdateStateListener.class);

        doThrow(new RemoteException("Some Err Msg"))
                .when(mockFotaUpdateStateListener)
                .onFotaUpdateStateChanged(any(EFotaUpdateState.class));

        mFotaUpdateStateSubscription.subscribeFotaUpdateState(mockFotaUpdateStateListener);

        verify(mockRemoteCallbackList, times(1)).register(mockFotaUpdateStateListener);
        verify(mockFotaUpdateStateListener, times(1))
                .onFotaUpdateStateChanged(EFotaUpdateState.UNKNOWN);
    }

    @Test
    public void unsubscribeFotaUpdateStateWithNullPtr() {
        mFotaUpdateStateSubscription.unsubscribeFotaUpdateState(null);
        verify(mockRemoteCallbackList, times(0)).unregister(any(IFotaUpdateStateListener.class));
    }

    @Test
    public void unsubscribeFotaUpdateStateWithNotNullPtr() {
        IFotaUpdateStateListener mockFotaUpdateStateListener = mock(IFotaUpdateStateListener.class);

        mFotaUpdateStateSubscription.unsubscribeFotaUpdateState(mockFotaUpdateStateListener);
        verify(mockRemoteCallbackList, times(1)).unregister(mockFotaUpdateStateListener);
    }
}

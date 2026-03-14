package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IOtaLockStateListener;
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
public class OtaLockStateSubscriptionTest {
    @Mock RemoteCallbackList<IOtaLockStateListener> mMockRemoteCallbackList;

    @Mock IOtaLockStateListener mOtaLockStateListener1;

    @Mock IOtaLockStateListener mOtaLockStateListener2;

    private OtaLockStateSubscription mOtaLockStateSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mOtaLockStateSubscription = new OtaLockStateSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void getOtaLockState() {
        for (EOtaLockState state : EOtaLockState.values()) {
            mOtaLockStateSubscription.onOtaLockStateChanged(state);
            Assert.assertEquals(mOtaLockStateSubscription.getOtaLockState(), state);
        }
    }

    @Test
    public void onOtaLockStateChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mOtaLockStateListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mOtaLockStateListener2);
        for (EOtaLockState state : EOtaLockState.values()) {
            mOtaLockStateSubscription.onOtaLockStateChanged(state);
            verify(mOtaLockStateListener1, times(1)).onOtaLockStateChanged(state);
            verify(mOtaLockStateListener2, times(1)).onOtaLockStateChanged(state);
        }
        verify(mMockRemoteCallbackList, times(EOtaLockState.values().length)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(EOtaLockState.values().length)).finishBroadcast();
    }

    @Test
    public void subscribeOtaLockState() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(mOtaLockStateListener1)
                .onOtaLockStateChanged(any(EOtaLockState.class));
        mOtaLockStateSubscription.subscribeOtaLockState(null);
        mOtaLockStateSubscription.subscribeOtaLockState(mOtaLockStateListener1);
        mOtaLockStateSubscription.subscribeOtaLockState(mOtaLockStateListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mOtaLockStateListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mOtaLockStateListener2);
        verify(mOtaLockStateListener1, times(1))
                .onOtaLockStateChanged(mOtaLockStateSubscription.getOtaLockState());
        verify(mOtaLockStateListener2, times(1))
                .onOtaLockStateChanged(mOtaLockStateSubscription.getOtaLockState());
    }

    @Test
    public void subscribeOtaLockNewState() throws RemoteException {
        mOtaLockStateSubscription.subscribeOtaLockStateWoNotification(null);
        mOtaLockStateSubscription.subscribeOtaLockStateWoNotification(mOtaLockStateListener1);
        mOtaLockStateSubscription.subscribeOtaLockStateWoNotification(mOtaLockStateListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mOtaLockStateListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mOtaLockStateListener2);
        verify(mOtaLockStateListener1, never())
                .onOtaLockStateChanged(mOtaLockStateSubscription.getOtaLockState());
        verify(mOtaLockStateListener2, never())
                .onOtaLockStateChanged(mOtaLockStateSubscription.getOtaLockState());
    }

    @Test
    public void unsubscribeOtaLockState() {
        mOtaLockStateSubscription.unsubscribeOtaLockState(null);
        mOtaLockStateSubscription.unsubscribeOtaLockState(mOtaLockStateListener1);
        mOtaLockStateSubscription.unsubscribeOtaLockState(mOtaLockStateListener2);

        verify(mMockRemoteCallbackList, never()).unregister(null);
        verify(mMockRemoteCallbackList, times(1)).unregister(mOtaLockStateListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mOtaLockStateListener2);
    }
}

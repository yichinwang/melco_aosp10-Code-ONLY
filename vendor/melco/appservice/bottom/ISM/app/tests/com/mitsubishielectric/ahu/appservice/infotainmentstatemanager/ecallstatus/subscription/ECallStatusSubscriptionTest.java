package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallStatusListener;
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
public class ECallStatusSubscriptionTest {
    @Mock RemoteCallbackList<IECallStatusListener> mMockRemoteCallbackList;

    @Mock IECallStatusListener mECallStatusListener1;

    @Mock IECallStatusListener mECallStatusListener2;

    private ECallStatusSubscription mECallStatusSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mECallStatusSubscription = new ECallStatusSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void getECallStatus() {
        for (EECallStatus state : EECallStatus.values()) {
            mECallStatusSubscription.onECallStatusChanged(state);
            Assert.assertEquals(mECallStatusSubscription.getECallStatus(), state);
        }
    }

    @Test
    public void onECallStatusChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mECallStatusListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mECallStatusListener2);
        for (EECallStatus state : EECallStatus.values()) {
            mECallStatusSubscription.onECallStatusChanged(state);
            verify(mECallStatusListener1, times(1)).onECallStatusChanged(state);
            verify(mECallStatusListener2, times(1)).onECallStatusChanged(state);
        }
        verify(mMockRemoteCallbackList, times(EECallStatus.values().length)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(EECallStatus.values().length)).finishBroadcast();
    }

    @Test
    public void subscribeECallStatus() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(mECallStatusListener1)
                .onECallStatusChanged(any(EECallStatus.class));
        mECallStatusSubscription.subscribeECallStatus(null);
        mECallStatusSubscription.subscribeECallStatus(mECallStatusListener1);
        mECallStatusSubscription.subscribeECallStatus(mECallStatusListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mECallStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mECallStatusListener2);
        verify(mECallStatusListener1, times(1))
                .onECallStatusChanged(mECallStatusSubscription.getECallStatus());
        verify(mECallStatusListener2, times(1))
                .onECallStatusChanged(mECallStatusSubscription.getECallStatus());
    }

    @Test
    public void subscribeECallNewStatus() throws RemoteException {
        mECallStatusSubscription.subscribeECallStatusWoNotification(null);
        mECallStatusSubscription.subscribeECallStatusWoNotification(mECallStatusListener1);
        mECallStatusSubscription.subscribeECallStatusWoNotification(mECallStatusListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mECallStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mECallStatusListener2);
        verify(mECallStatusListener1, never())
                .onECallStatusChanged(mECallStatusSubscription.getECallStatus());
        verify(mECallStatusListener2, never())
                .onECallStatusChanged(mECallStatusSubscription.getECallStatus());
    }

    @Test
    public void unsubscribeECallStatus() {
        mECallStatusSubscription.unsubscribeECallStatus(null);
        mECallStatusSubscription.unsubscribeECallStatus(mECallStatusListener1);
        mECallStatusSubscription.unsubscribeECallStatus(mECallStatusListener2);

        verify(mMockRemoteCallbackList, never()).unregister(null);
        verify(mMockRemoteCallbackList, times(1)).unregister(mECallStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mECallStatusListener2);
    }
}

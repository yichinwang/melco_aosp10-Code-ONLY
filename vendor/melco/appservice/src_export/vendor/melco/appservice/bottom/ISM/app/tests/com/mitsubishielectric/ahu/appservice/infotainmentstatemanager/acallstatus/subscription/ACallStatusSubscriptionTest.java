package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;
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
public class ACallStatusSubscriptionTest {
    @Mock RemoteCallbackList<IACallStatusListener> mMockRemoteCallbackList;

    @Mock IACallStatusListener mACallStatusListener1;

    @Mock IACallStatusListener mACallStatusListener2;

    private ACallStatusSubscription mACallStatusSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mACallStatusSubscription = new ACallStatusSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void getACallStatus() {
        for (EACallStatus state : EACallStatus.values()) {
            mACallStatusSubscription.onACallStatusChanged(state);
            Assert.assertEquals(mACallStatusSubscription.getACallStatus(), state);
        }
    }

    @Test
    public void onACallStatusChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mACallStatusListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mACallStatusListener2);
        for (EACallStatus state : EACallStatus.values()) {
            mACallStatusSubscription.onACallStatusChanged(state);
            verify(mACallStatusListener1, times(1)).onACallStatusChanged(state);
            verify(mACallStatusListener2, times(1)).onACallStatusChanged(state);
        }
        verify(mMockRemoteCallbackList, times(EACallStatus.values().length)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(EACallStatus.values().length)).finishBroadcast();
    }

    @Test
    public void subscribeACallStatus() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(mACallStatusListener1)
                .onACallStatusChanged(any(EACallStatus.class));
        mACallStatusSubscription.subscribeACallStatus(null);
        mACallStatusSubscription.subscribeACallStatus(mACallStatusListener1);
        mACallStatusSubscription.subscribeACallStatus(mACallStatusListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mACallStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mACallStatusListener2);
        verify(mACallStatusListener1, times(1))
                .onACallStatusChanged(mACallStatusSubscription.getACallStatus());
        verify(mACallStatusListener2, times(1))
                .onACallStatusChanged(mACallStatusSubscription.getACallStatus());
    }

    @Test
    public void subscribeACallNewStatus() throws RemoteException {
        mACallStatusSubscription.subscribeACallStatusWoNotification(null);
        mACallStatusSubscription.subscribeACallStatusWoNotification(mACallStatusListener1);
        mACallStatusSubscription.subscribeACallStatusWoNotification(mACallStatusListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mACallStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mACallStatusListener2);
        verify(mACallStatusListener1, never())
                .onACallStatusChanged(mACallStatusSubscription.getACallStatus());
        verify(mACallStatusListener2, never())
                .onACallStatusChanged(mACallStatusSubscription.getACallStatus());
    }

    @Test
    public void unsubscribeACallStatus() {
        mACallStatusSubscription.unsubscribeACallStatus(null);
        mACallStatusSubscription.unsubscribeACallStatus(mACallStatusListener1);
        mACallStatusSubscription.unsubscribeACallStatus(mACallStatusListener2);

        verify(mMockRemoteCallbackList, never()).unregister(null);
        verify(mMockRemoteCallbackList, times(1)).unregister(mACallStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mACallStatusListener2);
    }
}

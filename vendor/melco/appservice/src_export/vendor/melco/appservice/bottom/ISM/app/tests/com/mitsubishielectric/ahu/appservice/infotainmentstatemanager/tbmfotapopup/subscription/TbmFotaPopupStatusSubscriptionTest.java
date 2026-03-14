/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaPopupDisplayStatusListener;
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
public class TbmFotaPopupStatusSubscriptionTest {

    @Mock private RemoteCallbackList<ITbmFotaPopupDisplayStatusListener> mMockRemoteCallbackList;

    @Mock private ITbmFotaPopupDisplayStatusListener mTbmFotaPopupStatusListener1;

    @Mock private ITbmFotaPopupDisplayStatusListener mTbmFotaPopupStatusListener2;

    private TbmFotaPopupStatusSubscription mTbmFotaPopupStatusSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mTbmFotaPopupStatusSubscription =
                new TbmFotaPopupStatusSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void getTbmFotaPopupStatus() {
        for (ETbmFotaPopupStatus state : ETbmFotaPopupStatus.values()) {
            mTbmFotaPopupStatusSubscription.onTbmFotaPopupStatusNotification(state);
            Assert.assertEquals(mTbmFotaPopupStatusSubscription.getTbmFotaPopupStatus(), state);
        }
    }

    @Test
    public void onTbmFotaPopupStatusChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mTbmFotaPopupStatusListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mTbmFotaPopupStatusListener2);

        mTbmFotaPopupStatusSubscription.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.SHOW);

        verify(mTbmFotaPopupStatusListener1, times(1))
                .onTbmFotaPopupStatusChanged(ETbmFotaPopupStatus.SHOW);
        verify(mTbmFotaPopupStatusListener2, times(1))
                .onTbmFotaPopupStatusChanged(ETbmFotaPopupStatus.SHOW);
        verify(mMockRemoteCallbackList, times(1)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(1)).finishBroadcast();
    }

    @Test
    public void catchRemoteExceptionAndNotifyAllOtherListeners() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mTbmFotaPopupStatusListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mTbmFotaPopupStatusListener2);
        doThrow(new RemoteException("Some Err Msg"))
                .when(mTbmFotaPopupStatusListener1)
                .onTbmFotaPopupStatusChanged(any(ETbmFotaPopupStatus.class));

        mTbmFotaPopupStatusSubscription.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.SHOW);

        verify(mTbmFotaPopupStatusListener1, times(1))
                .onTbmFotaPopupStatusChanged(ETbmFotaPopupStatus.SHOW);
        verify(mTbmFotaPopupStatusListener2, times(1))
                .onTbmFotaPopupStatusChanged(ETbmFotaPopupStatus.SHOW);
    }

    @Test
    public void tbmFotaPopupStatusNotChanged() throws RemoteException {
        mTbmFotaPopupStatusSubscription.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.HIDE);

        verifyZeroInteractions(mTbmFotaPopupStatusListener1);
        verifyZeroInteractions(mTbmFotaPopupStatusListener2);
        verify(mMockRemoteCallbackList, times(0)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(0)).finishBroadcast();
    }

    @Test
    public void subscribeTbmFotaPopupStatusSuccess() throws RemoteException {
        mTbmFotaPopupStatusSubscription.subscribeTbmFotaPopupStatus(mTbmFotaPopupStatusListener1);
        mTbmFotaPopupStatusSubscription.subscribeTbmFotaPopupStatus(mTbmFotaPopupStatusListener2);

        verify(mMockRemoteCallbackList, times(1)).register(mTbmFotaPopupStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mTbmFotaPopupStatusListener2);
        verify(mTbmFotaPopupStatusListener1, times(1))
                .onTbmFotaPopupStatusChanged(
                        mTbmFotaPopupStatusSubscription.getTbmFotaPopupStatus());
        verify(mTbmFotaPopupStatusListener2, times(1))
                .onTbmFotaPopupStatusChanged(
                        mTbmFotaPopupStatusSubscription.getTbmFotaPopupStatus());
    }

    @Test
    public void subscribeTbmFotaPopupNewStatusSuccess() throws RemoteException {
        mTbmFotaPopupStatusSubscription.subscribeTbmFotaPopupStatusWoNotification(
                mTbmFotaPopupStatusListener1);
        mTbmFotaPopupStatusSubscription.subscribeTbmFotaPopupStatusWoNotification(
                mTbmFotaPopupStatusListener2);

        verify(mMockRemoteCallbackList, times(1)).register(mTbmFotaPopupStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mTbmFotaPopupStatusListener2);
        verify(mTbmFotaPopupStatusListener1, times(0))
                .onTbmFotaPopupStatusChanged(
                        mTbmFotaPopupStatusSubscription.getTbmFotaPopupStatus());
        verify(mTbmFotaPopupStatusListener2, times(0))
                .onTbmFotaPopupStatusChanged(
                        mTbmFotaPopupStatusSubscription.getTbmFotaPopupStatus());
    }

    @Test
    public void subscribeTbmFotaPopupStatusFail() throws RemoteException {
        mTbmFotaPopupStatusSubscription.subscribeTbmFotaPopupStatus(null);

        verifyZeroInteractions(mMockRemoteCallbackList);
    }

    @Test
    public void subscribeTbmFotaPopupNewStatusFail() throws RemoteException {
        mTbmFotaPopupStatusSubscription.subscribeTbmFotaPopupStatusWoNotification(null);

        verifyZeroInteractions(mMockRemoteCallbackList);
    }

    @Test
    public void unsubscribeTbmFotaPopupStatus() {
        mTbmFotaPopupStatusSubscription.unsubscribeTbmFotaPopupStatus(mTbmFotaPopupStatusListener1);
        mTbmFotaPopupStatusSubscription.unsubscribeTbmFotaPopupStatus(mTbmFotaPopupStatusListener2);

        verify(mMockRemoteCallbackList, times(1)).unregister(mTbmFotaPopupStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mTbmFotaPopupStatusListener2);
    }

    @Test
    public void unsubscribeTbmFotaPopupStatusFail() throws RemoteException {
        mTbmFotaPopupStatusSubscription.unsubscribeTbmFotaPopupStatus(null);

        verifyZeroInteractions(mMockRemoteCallbackList);
    }
}

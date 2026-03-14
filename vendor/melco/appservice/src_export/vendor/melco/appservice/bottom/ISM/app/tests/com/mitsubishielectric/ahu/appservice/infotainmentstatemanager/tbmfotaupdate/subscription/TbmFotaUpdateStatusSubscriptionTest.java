/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaUpdateStatusListener;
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
public class TbmFotaUpdateStatusSubscriptionTest {

    @Mock RemoteCallbackList<ITbmFotaUpdateStatusListener> mMockRemoteCallbackList;

    @Mock ITbmFotaUpdateStatusListener mTbmFotaUpdateStatusListener1;

    @Mock ITbmFotaUpdateStatusListener mTbmFotaUpdateStatusListener2;

    private TbmFotaUpdateStatusSubscription mTbmFotaUpdateStatusSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mTbmFotaUpdateStatusSubscription =
                new TbmFotaUpdateStatusSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void getTbmFotaUpdateStatus() {
        for (ETbmFotaUpdateStatus state : ETbmFotaUpdateStatus.values()) {
            mTbmFotaUpdateStatusSubscription.onTbmFotaUpdateStatusNotification(state);
            Assert.assertEquals(mTbmFotaUpdateStatusSubscription.getTbmFotaUpdateStatus(), state);
        }
    }

    @Test
    public void onTbmFotaUpdateStatusChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mTbmFotaUpdateStatusListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mTbmFotaUpdateStatusListener2);
        for (ETbmFotaUpdateStatus state : ETbmFotaUpdateStatus.values()) {
            mTbmFotaUpdateStatusSubscription.onTbmFotaUpdateStatusNotification(state);
            verify(mTbmFotaUpdateStatusListener1, times(1)).onTbmFotaUpdateStatusChanged(state);
            verify(mTbmFotaUpdateStatusListener2, times(1)).onTbmFotaUpdateStatusChanged(state);
        }
        verify(mMockRemoteCallbackList, times(ETbmFotaUpdateStatus.values().length))
                .beginBroadcast();
        verify(mMockRemoteCallbackList, times(ETbmFotaUpdateStatus.values().length))
                .finishBroadcast();
    }

    @Test
    public void subscribeTbmFotaUpdateStatus() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(mTbmFotaUpdateStatusListener1)
                .onTbmFotaUpdateStatusChanged(any(ETbmFotaUpdateStatus.class));
        mTbmFotaUpdateStatusSubscription.subscribeTbmFotaUpdateStatus(null);
        mTbmFotaUpdateStatusSubscription.subscribeTbmFotaUpdateStatus(
                mTbmFotaUpdateStatusListener1);
        mTbmFotaUpdateStatusSubscription.subscribeTbmFotaUpdateStatus(
                mTbmFotaUpdateStatusListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mTbmFotaUpdateStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mTbmFotaUpdateStatusListener2);
        verify(mTbmFotaUpdateStatusListener1, times(1))
                .onTbmFotaUpdateStatusChanged(
                        mTbmFotaUpdateStatusSubscription.getTbmFotaUpdateStatus());
        verify(mTbmFotaUpdateStatusListener2, times(1))
                .onTbmFotaUpdateStatusChanged(
                        mTbmFotaUpdateStatusSubscription.getTbmFotaUpdateStatus());
    }

    @Test
    public void subscribeTbmFotaUpdateNewStatus() throws RemoteException {
        mTbmFotaUpdateStatusSubscription.subscribeTbmFotaUpdateStatusWoNotification(null);
        mTbmFotaUpdateStatusSubscription.subscribeTbmFotaUpdateStatusWoNotification(
                mTbmFotaUpdateStatusListener1);
        mTbmFotaUpdateStatusSubscription.subscribeTbmFotaUpdateStatusWoNotification(
                mTbmFotaUpdateStatusListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mTbmFotaUpdateStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mTbmFotaUpdateStatusListener2);
        verify(mTbmFotaUpdateStatusListener1, never())
                .onTbmFotaUpdateStatusChanged(
                        mTbmFotaUpdateStatusSubscription.getTbmFotaUpdateStatus());
        verify(mTbmFotaUpdateStatusListener2, never())
                .onTbmFotaUpdateStatusChanged(
                        mTbmFotaUpdateStatusSubscription.getTbmFotaUpdateStatus());
    }

    @Test
    public void unsubscribeTbmFotaUpdateStatus() {
        mTbmFotaUpdateStatusSubscription.unsubscribeTbmFotaUpdateStatus(null);
        mTbmFotaUpdateStatusSubscription.unsubscribeTbmFotaUpdateStatus(
                mTbmFotaUpdateStatusListener1);
        mTbmFotaUpdateStatusSubscription.unsubscribeTbmFotaUpdateStatus(
                mTbmFotaUpdateStatusListener2);

        verify(mMockRemoteCallbackList, never()).unregister(null);
        verify(mMockRemoteCallbackList, times(1)).unregister(mTbmFotaUpdateStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mTbmFotaUpdateStatusListener2);
    }
}

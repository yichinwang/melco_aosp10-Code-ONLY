/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISecondAppPopupStatusListener;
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
public class SecondAppPopupStatusSubscriptionTest {
    @Mock RemoteCallbackList<ISecondAppPopupStatusListener> mMockRemoteCallbackList;

    @Mock ISecondAppPopupStatusListener mSecondAppPopupStatusListener1;

    @Mock ISecondAppPopupStatusListener mSecondAppPopupStatusListener2;

    private SecondAppPopupStatusSubscription mSecondAppPopupStatusSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        mSecondAppPopupStatusSubscription =
                new SecondAppPopupStatusSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void getSecondAppPopupStatus() {
        for (ESecondAppPopupStatus state : ESecondAppPopupStatus.values()) {
            mSecondAppPopupStatusSubscription.onSecondAppPopupStatusChanged(state);
            Assert.assertEquals(mSecondAppPopupStatusSubscription.getSecondAppPopupStatus(), state);
        }
    }

    @Test
    public void onSecondAppPopupStatusChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0))
                .thenReturn(mSecondAppPopupStatusListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1))
                .thenReturn(mSecondAppPopupStatusListener2);
        for (ESecondAppPopupStatus state : ESecondAppPopupStatus.values()) {
            mSecondAppPopupStatusSubscription.onSecondAppPopupStatusChanged(state);
            verify(mSecondAppPopupStatusListener1, times(1)).onSecondAppPopupStatusChanged(state);
            verify(mSecondAppPopupStatusListener2, times(1)).onSecondAppPopupStatusChanged(state);
        }
        verify(mMockRemoteCallbackList, times(ESecondAppPopupStatus.values().length))
                .beginBroadcast();
        verify(mMockRemoteCallbackList, times(ESecondAppPopupStatus.values().length))
                .finishBroadcast();
    }

    @Test
    public void subscribeSecondAppPopupStatus() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(mSecondAppPopupStatusListener1)
                .onSecondAppPopupStatusChanged(any(ESecondAppPopupStatus.class));
        mSecondAppPopupStatusSubscription.subscribeSecondAppPopupStatus(null);
        mSecondAppPopupStatusSubscription.subscribeSecondAppPopupStatus(
                mSecondAppPopupStatusListener1);
        mSecondAppPopupStatusSubscription.subscribeSecondAppPopupStatus(
                mSecondAppPopupStatusListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mSecondAppPopupStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mSecondAppPopupStatusListener2);
        verify(mSecondAppPopupStatusListener1, times(1))
                .onSecondAppPopupStatusChanged(
                        mSecondAppPopupStatusSubscription.getSecondAppPopupStatus());
        verify(mSecondAppPopupStatusListener2, times(1))
                .onSecondAppPopupStatusChanged(
                        mSecondAppPopupStatusSubscription.getSecondAppPopupStatus());
    }

    @Test
    public void subscribeSecondAppPopupNewStatus() throws RemoteException {
        mSecondAppPopupStatusSubscription.subscribeSecondAppPopupStatusWoNotification(null);
        mSecondAppPopupStatusSubscription.subscribeSecondAppPopupStatusWoNotification(
                mSecondAppPopupStatusListener1);
        mSecondAppPopupStatusSubscription.subscribeSecondAppPopupStatusWoNotification(
                mSecondAppPopupStatusListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mSecondAppPopupStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mSecondAppPopupStatusListener2);
        verify(mSecondAppPopupStatusListener1, never())
                .onSecondAppPopupStatusChanged(
                        mSecondAppPopupStatusSubscription.getSecondAppPopupStatus());
        verify(mSecondAppPopupStatusListener2, never())
                .onSecondAppPopupStatusChanged(
                        mSecondAppPopupStatusSubscription.getSecondAppPopupStatus());
    }

    @Test
    public void unsubscribeSecondAppPopupStatus() {
        mSecondAppPopupStatusSubscription.unsubscribeSecondAppPopupStatus(null);
        mSecondAppPopupStatusSubscription.unsubscribeSecondAppPopupStatus(
                mSecondAppPopupStatusListener1);
        mSecondAppPopupStatusSubscription.unsubscribeSecondAppPopupStatus(
                mSecondAppPopupStatusListener2);

        verify(mMockRemoteCallbackList, never()).unregister(null);
        verify(mMockRemoteCallbackList, times(1)).unregister(mSecondAppPopupStatusListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mSecondAppPopupStatusListener2);
    }
}

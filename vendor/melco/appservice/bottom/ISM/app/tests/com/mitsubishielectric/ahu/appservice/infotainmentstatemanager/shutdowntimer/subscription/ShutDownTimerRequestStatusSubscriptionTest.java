/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IShutDownTimerRequestListener;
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
public class ShutDownTimerRequestStatusSubscriptionTest {
    @Mock RemoteCallbackList<IShutDownTimerRequestListener> mMockRemoteCallbackList;

    @Mock IShutDownTimerRequestListener mShutDownTimerRequestListener1;

    @Mock IShutDownTimerRequestListener mShutDownTimerRequestListener2;

    private ShutDownTimerRequestStatusSubscription mShutDownTimerRequestStatusSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mShutDownTimerRequestStatusSubscription =
                new ShutDownTimerRequestStatusSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void getSecondAppPopupStatus() {
        for (EShutDownTimerRequest state : EShutDownTimerRequest.values()) {
            mShutDownTimerRequestStatusSubscription.onShutDownTimerRequestStatusChanged(state);
            Assert.assertEquals(
                    mShutDownTimerRequestStatusSubscription.getShutDownTimerRequestStatus(), state);
        }
    }

    @Test
    public void onSecondAppPopupStatusChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0))
                .thenReturn(mShutDownTimerRequestListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1))
                .thenReturn(mShutDownTimerRequestListener2);
        for (EShutDownTimerRequest state : EShutDownTimerRequest.values()) {
            mShutDownTimerRequestStatusSubscription.onShutDownTimerRequestStatusChanged(state);
            verify(mShutDownTimerRequestListener1, times(1)).onShutDownTimerRequestChanged(state);
            verify(mShutDownTimerRequestListener2, times(1)).onShutDownTimerRequestChanged(state);
        }
        verify(mMockRemoteCallbackList, times(EShutDownTimerRequest.values().length))
                .beginBroadcast();
        verify(mMockRemoteCallbackList, times(EShutDownTimerRequest.values().length))
                .finishBroadcast();
    }

    @Test
    public void subscribeSecondAppPopupStatus() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(mShutDownTimerRequestListener1)
                .onShutDownTimerRequestChanged(any(EShutDownTimerRequest.class));
        mShutDownTimerRequestStatusSubscription.subscribeShutDownTimerRequestStatus(null);
        mShutDownTimerRequestStatusSubscription.subscribeShutDownTimerRequestStatus(
                mShutDownTimerRequestListener1);
        mShutDownTimerRequestStatusSubscription.subscribeShutDownTimerRequestStatus(
                mShutDownTimerRequestListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mShutDownTimerRequestListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mShutDownTimerRequestListener2);
        verify(mShutDownTimerRequestListener1, times(1))
                .onShutDownTimerRequestChanged(
                        mShutDownTimerRequestStatusSubscription.getShutDownTimerRequestStatus());
        verify(mShutDownTimerRequestListener2, times(1))
                .onShutDownTimerRequestChanged(
                        mShutDownTimerRequestStatusSubscription.getShutDownTimerRequestStatus());
    }

    @Test
    public void subscribeSecondAppPopupNewStatus() throws RemoteException {
        mShutDownTimerRequestStatusSubscription.subscribeShutDownTimerRequestStatusWoNotification(
                null);
        mShutDownTimerRequestStatusSubscription.subscribeShutDownTimerRequestStatusWoNotification(
                mShutDownTimerRequestListener1);
        mShutDownTimerRequestStatusSubscription.subscribeShutDownTimerRequestStatusWoNotification(
                mShutDownTimerRequestListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mShutDownTimerRequestListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mShutDownTimerRequestListener2);
        verify(mShutDownTimerRequestListener1, never())
                .onShutDownTimerRequestChanged(
                        mShutDownTimerRequestStatusSubscription.getShutDownTimerRequestStatus());
        verify(mShutDownTimerRequestListener2, never())
                .onShutDownTimerRequestChanged(
                        mShutDownTimerRequestStatusSubscription.getShutDownTimerRequestStatus());
    }

    @Test
    public void unsubscribeSecondAppPopupStatus() {
        mShutDownTimerRequestStatusSubscription.unsubscribeShutDownTimerRequestStatus(null);
        mShutDownTimerRequestStatusSubscription.unsubscribeShutDownTimerRequestStatus(
                mShutDownTimerRequestListener1);
        mShutDownTimerRequestStatusSubscription.unsubscribeShutDownTimerRequestStatus(
                mShutDownTimerRequestListener2);

        verify(mMockRemoteCallbackList, never()).unregister(null);
        verify(mMockRemoteCallbackList, times(1)).unregister(mShutDownTimerRequestListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mShutDownTimerRequestListener2);
    }
}

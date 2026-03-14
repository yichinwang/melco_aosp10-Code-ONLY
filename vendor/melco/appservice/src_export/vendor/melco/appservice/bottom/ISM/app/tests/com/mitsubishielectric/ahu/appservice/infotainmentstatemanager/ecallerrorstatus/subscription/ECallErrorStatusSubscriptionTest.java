/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallErrorStatusListener;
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
public class ECallErrorStatusSubscriptionTest {
    private ECallErrorStatusSubscription mECallErrorStatusSubscription;

    @Mock RemoteCallbackList<IECallErrorStatusListener> mMockRemoteCallbackList;

    @Mock IECallErrorStatusListener mMockECallStatusListener;

    @Before
    public void createECallErrorStatusSubscription() {
        mockStatic(MLog.class);
        mECallErrorStatusSubscription = new ECallErrorStatusSubscription(mMockRemoteCallbackList);
    }

    /**
     * Verifies that the listener can be subscribed and notified about current EECallErrorStatus
     * status. When the listener is unsubscribed, the notification about current EECallErrorStatus
     * status is blocked.
     */
    @Test
    public void subscriptionUnsubscriptionTest() throws RemoteException {
        EECallErrorStatus status = EECallErrorStatus.ON;

        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mMockECallStatusListener);
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(1);

        mECallErrorStatusSubscription.subscribeECallErrorStatus(mMockECallStatusListener);
        verify(mMockECallStatusListener, times(1))
                .onECallErrorStatusChanged(any(EECallErrorStatus.class));

        mECallErrorStatusSubscription.onECallErrorStatusChanged(status);
        verify(mMockECallStatusListener, times(1)).onECallErrorStatusChanged(status);

        mECallErrorStatusSubscription.unsubscribeECallErrorStatus(mMockECallStatusListener);
        verify(mMockRemoteCallbackList, times(1)).unregister(mMockECallStatusListener);
    }

    @Test
    public void subscribeEcallErrorNewStatus() throws RemoteException {
        mECallErrorStatusSubscription.subscribeECallErrorStatusWoNotification(
                mMockECallStatusListener);
        verify(mMockRemoteCallbackList).register(mMockECallStatusListener);
        verify(mMockECallStatusListener, never())
                .onECallErrorStatusChanged(any(EECallErrorStatus.class));
    }

    /**
     * Verifies that the function getECallErrorStatusTest() of ECallErrorStatusSubscription module
     * returns correct EECallErrorStatus status.
     */
    @Test
    public void getECallErrorStatusTest() {
        for (EECallErrorStatus status : EECallErrorStatus.values()) {
            mECallErrorStatusSubscription.onECallErrorStatusChanged(status);
            Assert.assertEquals(mECallErrorStatusSubscription.getECallErrorStatus(), status);
        }
    }

    /**
     * Verifies that the passed listener is null object
     *
     * @throws RemoteException
     */
    @Test
    public void subscribeECallErrorStatusListenerIsNull() throws RemoteException {
        mECallErrorStatusSubscription.subscribeECallErrorStatus(null);
        verify(mMockRemoteCallbackList, times(0)).register(mMockECallStatusListener);
        verify(mMockECallStatusListener, times(0)).onECallErrorStatusChanged(any());
    }

    @Test
    public void subscribeECallErrorNewStatusListenerIsNull() throws RemoteException {
        mECallErrorStatusSubscription.subscribeECallErrorStatusWoNotification(null);
        verifyZeroInteractions(mMockRemoteCallbackList);
        verifyZeroInteractions(mMockECallStatusListener);
    }

    /** Verifies that the passed listener is null object */
    @Test
    public void unsubscribeECallErrorStatusListenerIsNull() {
        mECallErrorStatusSubscription.unsubscribeECallErrorStatus(null);
        verify(mMockRemoteCallbackList, times(0)).unregister(mMockECallStatusListener);
        verifyZeroInteractions(mMockECallStatusListener);
    }

    /**
     * Verifies that the method notifyListener() can throw and handle thrown RemoteException
     *
     * @throws RemoteException
     */
    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mMockECallStatusListener)
                .onECallErrorStatusChanged(any());
        mECallErrorStatusSubscription.subscribeECallErrorStatus(mMockECallStatusListener);
        verify(mMockECallStatusListener).onECallErrorStatusChanged(EECallErrorStatus.OFF);
    }
}

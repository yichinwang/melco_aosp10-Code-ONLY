/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class HmiLastModeReadySubscriptionTest {

    private IHmiLastModeReadyListener mListenerMock1 = mock(IHmiLastModeReadyListener.class);
    private IHmiLastModeReadyListener mListenerMock2 = mock(IHmiLastModeReadyListener.class);
    private RemoteCallbackList<IHmiLastModeReadyListener> mListenersListMock =
            mock(RemoteCallbackList.class);
    private final int mSubscriptionListSize = 2;
    private final int mListener1Idx = 0;
    private final int mListener2Idx = 1;

    private final HmiLastModeReadySubscription mHmiLastModeReadySubscription;

    public HmiLastModeReadySubscriptionTest() {
        mockStatic(MLog.class);
        mHmiLastModeReadySubscription = new HmiLastModeReadySubscription(mListenersListMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new HmiLastModeReadySubscription(null);
    }

    @Test
    public void subscribeHmiLastModeReadyStatusWithNullListener() {
        mHmiLastModeReadySubscription.subscribeHmiLastModeReadyStatus(null);

        verifyZeroInteractions(mListenersListMock);
    }

    @Test
    public void subscribeHmiLastModeReadyNewStatusWithNullListener() {
        mHmiLastModeReadySubscription.subscribeHmiLastModeReadyStatusWoNotification(null);

        verifyZeroInteractions(mListenersListMock);
    }

    @Test
    public void subscribeHmiLastModeReadyStatusBeforeLastModeReady() {
        final IHmiLastModeReadyListener listener = mock(IHmiLastModeReadyListener.class);
        mHmiLastModeReadySubscription.subscribeHmiLastModeReadyStatus(listener);

        verify(mListenersListMock).register(listener);
        verifyZeroInteractions(listener);
    }

    @Test
    public void subscribeHmiLastModeReadyNewStatusBeforeLastModeReady() {
        final IHmiLastModeReadyListener listener = mock(IHmiLastModeReadyListener.class);
        mHmiLastModeReadySubscription.subscribeHmiLastModeReadyStatusWoNotification(listener);

        verify(mListenersListMock).register(listener);
        verifyZeroInteractions(listener);
    }

    @Test
    public void subscribeHmiLastModeReadyStatusAfterLastModeReady() throws RemoteException {
        mHmiLastModeReadySubscription.onHmiLastModeReady();

        final IHmiLastModeReadyListener listener = mock(IHmiLastModeReadyListener.class);
        mHmiLastModeReadySubscription.subscribeHmiLastModeReadyStatus(listener);

        verify(mListenersListMock).register(listener);
        verify(listener).notifyLastModeReady();
    }

    @Test
    public void subscribeHmiLastModeReadyNewStatusAfterLastModeReady() throws RemoteException {
        mHmiLastModeReadySubscription.onHmiLastModeReady();

        final IHmiLastModeReadyListener listener = mock(IHmiLastModeReadyListener.class);
        mHmiLastModeReadySubscription.subscribeHmiLastModeReadyStatusWoNotification(listener);

        verify(mListenersListMock).register(listener);
        verify(listener, never()).notifyLastModeReady();
    }

    @Test
    public void unsubscribeHmiLastModeReadyStatusWithNullListener() {
        mHmiLastModeReadySubscription.unsubscribeHmiLastModeReadyStatus(null);

        verifyZeroInteractions(mListenersListMock);
    }

    @Test
    public void unsubscribeHmiLastModeReadyStatus() {
        final IHmiLastModeReadyListener listener = mock(IHmiLastModeReadyListener.class);
        mHmiLastModeReadySubscription.unsubscribeHmiLastModeReadyStatus(listener);

        verify(mListenersListMock).unregister(listener);
    }

    @Test
    public void onHmiLastModeReady() throws RemoteException {
        when(mListenersListMock.beginBroadcast()).thenReturn(mSubscriptionListSize);
        when(mListenersListMock.getBroadcastItem(mListener1Idx)).thenReturn(mListenerMock1);
        when(mListenersListMock.getBroadcastItem(mListener2Idx)).thenReturn(mListenerMock2);

        mHmiLastModeReadySubscription.onHmiLastModeReady();

        verify(mListenerMock1).notifyLastModeReady();
        verify(mListenerMock2).notifyLastModeReady();
    }

    @Test
    public void onHmiLastModeReadyWithException() throws RemoteException {
        when(mListenersListMock.beginBroadcast()).thenReturn(mSubscriptionListSize);
        when(mListenersListMock.getBroadcastItem(mListener1Idx)).thenReturn(mListenerMock1);
        when(mListenersListMock.getBroadcastItem(mListener2Idx)).thenReturn(mListenerMock2);
        doThrow(new RemoteException()).when(mListenerMock1).notifyLastModeReady();

        mHmiLastModeReadySubscription.onHmiLastModeReady();

        verify(mListenerMock1).notifyLastModeReady();
        verify(mListenerMock2).notifyLastModeReady();
    }
}

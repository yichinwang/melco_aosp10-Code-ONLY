/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ErrorStatusSubscriptionTest {
    @Mock
    private IErrorCallBack mListenerMock;

    @Mock
    private RemoteCallbackList<IErrorCallBack> mListenersListMock;

    private ErrorStatusSubscription mSubscribtion;

    @Before
    public void setUp() {
        mSubscribtion = new ErrorStatusSubscription(mListenersListMock);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mSubscribtion = new ErrorStatusSubscription(null);
    }

    @Test
    public void subscribeNull() {
        mSubscribtion.subscribe(null);
        verifyZeroInteractions(mListenersListMock);
    }

    @Test
    public void unsubscribeNull() {
        mSubscribtion.unsubscribe(null);
        verifyZeroInteractions(mListenersListMock);
    }

    @Test
    public void subscribeListener() throws RemoteException {
        doThrow(new RemoteException("error!")).when(mListenerMock).onWifiFailStsChanged(any(EFailStatus.class));
        mSubscribtion.subscribe(mListenerMock);
        verify(mListenersListMock, times(1)).register(mListenerMock);
        verify(mListenerMock, times(1)).onBubFailStsChanged(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
        verify(mListenerMock, times(1)).onWifiFailStsChanged(EFailStatus.DEFAULT);
        verify(mListenerMock, times(1)).onSystemFailStsChanged(EFailStatus.DEFAULT);
        verify(mListenerMock, times(1)).onGpsFailStsChanged(EFailStatus.DEFAULT);
        verify(mListenerMock, times(1)).onEcallFailStsChanged(EFailStatus.DEFAULT);
    }

    @Test
    public void unsubscribeListener() throws RemoteException {
        mSubscribtion.unsubscribe(mListenerMock);
        verify(mListenersListMock, times(1)).unregister(mListenerMock);
    }

    @Test
    public void onBubFailChange() throws RemoteException {
        when(mListenersListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        when(mListenersListMock.beginBroadcast()).thenReturn(1);

        for (EBUBFailStatus status : EBUBFailStatus.values()) {
            mSubscribtion.onBubFailChange(status);
            verify(mListenerMock, times(1)).onBubFailStsChanged(status);
        }
    }

    @Test
    public void onGpsFailChanged() throws RemoteException {
        when(mListenersListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        when(mListenersListMock.beginBroadcast()).thenReturn(1);
        for (EFailStatus status : EFailStatus.values()) {
            mSubscribtion.onGpsFailChanged(status);
            verify(mListenerMock, times(1)).onGpsFailStsChanged(status);
        }

    }

    @Test
    public void onSosFailChanged() throws RemoteException {
        when(mListenersListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        when(mListenersListMock.beginBroadcast()).thenReturn(1);
        for (EFailStatus status : EFailStatus.values()) {
            mSubscribtion.onSosFailChanged(status);
            verify(mListenerMock, times(1)).onEcallFailStsChanged(status);
        }

    }

    @Test
    public void onSystemFailChanged() throws RemoteException {
        when(mListenersListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        when(mListenersListMock.beginBroadcast()).thenReturn(1);
        for (EFailStatus status : EFailStatus.values()) {
            mSubscribtion.onSystemFailChanged(status);
            verify(mListenerMock, times(1)).onSystemFailStsChanged(status);
        }
    }

    @Test
    public void onWiFiFailChanged() throws RemoteException {
        when(mListenersListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        when(mListenersListMock.beginBroadcast()).thenReturn(1);
        for (EFailStatus status : EFailStatus.values()) {
            mSubscribtion.onWiFiFailChanged(status);
            verify(mListenerMock, times(1)).onWifiFailStsChanged(status);
        }
    }

    @Test
    public void notifyAllListeners() throws RemoteException {
        doThrow(new RemoteException("error!")).when(mListenerMock).onWifiFailStsChanged(any(EFailStatus.class));
        IErrorCallBack mListenerMock2 = mock(IErrorCallBack.class);
        mSubscribtion.subscribe(mListenerMock2);
        when(mListenersListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        when(mListenersListMock.getBroadcastItem(1)).thenReturn(mListenerMock2);
        when(mListenersListMock.beginBroadcast()).thenReturn(2);
        mSubscribtion.onWiFiFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mListenerMock, times(1)).onWifiFailStsChanged(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mListenerMock2, times(1)).onWifiFailStsChanged(EFailStatus.FAIL_STATUS_PRESENT);
    }

    @Test
    public void getWiFiFailSts() {
        for (EFailStatus givenEFailStatus : EFailStatus.values()) {
            mSubscribtion.onWiFiFailChanged(givenEFailStatus);

            Assert.assertEquals(givenEFailStatus, mSubscribtion.getWiFiFailSts());
        }
    }

    @Test
    public void getGPSFailSts() {
        for (EFailStatus givenEFailStatus : EFailStatus.values()) {
            mSubscribtion.onGpsFailChanged(givenEFailStatus);

            Assert.assertEquals(givenEFailStatus, mSubscribtion.getGPSFailSts());
        }
    }

    @Test
    public void getEcallFailSts() {
        for (EFailStatus givenEFailStatus : EFailStatus.values()) {
            mSubscribtion.onSosFailChanged(givenEFailStatus);

            Assert.assertEquals(givenEFailStatus, mSubscribtion.getEcallFailSts());
        }
    }

    @Test
    public void getSystemFailSts() {
        for (EFailStatus givenEFailStatus : EFailStatus.values()) {
            mSubscribtion.onSystemFailChanged(givenEFailStatus);

            Assert.assertEquals(givenEFailStatus, mSubscribtion.getSystemFailSts());
        }
    }

    @Test
    public void getBUBFailSts() {
        for (EBUBFailStatus givenEBUBFailStatus : EBUBFailStatus.values()) {
            mSubscribtion.onBubFailChange(givenEBUBFailStatus);

            Assert.assertEquals(givenEBUBFailStatus, mSubscribtion.getBUBFailSts());
        }
    }
}
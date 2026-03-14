/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRadioOffDelayListener;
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
public class RadioOffDelaySubscriptionTest {

    @Mock private RemoteCallbackList<IRadioOffDelayListener> mMockRemoteCallbackList;

    @Mock private IRadioOffDelayListener mRadioOffDelayListener1;

    @Mock private IRadioOffDelayListener mRadioOffDelayListener2;

    private final int mDelayValue = 1000;
    private RadioOffDelaySubscription mRadioOffDelaySubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        mRadioOffDelaySubscription = new RadioOffDelaySubscription(mMockRemoteCallbackList);
    }

    @Test(expected = NullPointerException.class)
    public void listenerListIsNull() {
        mRadioOffDelaySubscription = new RadioOffDelaySubscription(null);
    }

    @Test
    public void getRadioOffDelay() {
        mRadioOffDelaySubscription.onRadioOffDelayChanged(mDelayValue);
        Assert.assertEquals(mRadioOffDelaySubscription.getRadioOffDelay(), mDelayValue);
    }

    @Test
    public void onRadioOffDelayChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mRadioOffDelayListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mRadioOffDelayListener2);

        mRadioOffDelaySubscription.onRadioOffDelayChanged(mDelayValue);

        verify(mRadioOffDelayListener1, times(1)).onDelayValueChange(mDelayValue);
        verify(mRadioOffDelayListener2, times(1)).onDelayValueChange(mDelayValue);
        verify(mMockRemoteCallbackList, times(1)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(1)).finishBroadcast();
    }

    @Test
    public void catchRemoteExceptionAndNotifyAllOtherListeners() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mRadioOffDelayListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mRadioOffDelayListener2);
        doThrow(new RemoteException("Some Err Msg"))
                .when(mRadioOffDelayListener1)
                .onDelayValueChange(anyInt());

        mRadioOffDelaySubscription.onRadioOffDelayChanged(mDelayValue);

        verify(mRadioOffDelayListener1, times(1)).onDelayValueChange(mDelayValue);
        verify(mRadioOffDelayListener2, times(1)).onDelayValueChange(mDelayValue);
    }

    @Test
    public void onRadioOffDelayNotChanged() throws RemoteException {
        mRadioOffDelaySubscription.onRadioOffDelayChanged(0);

        verifyZeroInteractions(mRadioOffDelayListener1);
        verifyZeroInteractions(mRadioOffDelayListener2);
        verify(mMockRemoteCallbackList, times(0)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(0)).finishBroadcast();
    }

    @Test
    public void subscribeRadioOffDelaySuccess() throws RemoteException {
        mRadioOffDelaySubscription.subscribeRadioOffDelay(mRadioOffDelayListener1);
        mRadioOffDelaySubscription.subscribeRadioOffDelay(mRadioOffDelayListener2);

        verify(mMockRemoteCallbackList, times(1)).register(mRadioOffDelayListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mRadioOffDelayListener2);
        verify(mRadioOffDelayListener1, times(1))
                .onDelayValueChange(mRadioOffDelaySubscription.getRadioOffDelay());
        verify(mRadioOffDelayListener2, times(1))
                .onDelayValueChange(mRadioOffDelaySubscription.getRadioOffDelay());
    }

    @Test
    public void subscribeRadioOffDelayFail() throws RemoteException {
        mRadioOffDelaySubscription.subscribeRadioOffDelay(null);

        verifyZeroInteractions(mMockRemoteCallbackList);
    }

    @Test
    public void unsubscribeRadioOffDelay() {
        mRadioOffDelaySubscription.unsubscribeRadioOffDelay(mRadioOffDelayListener1);
        mRadioOffDelaySubscription.unsubscribeRadioOffDelay(mRadioOffDelayListener2);

        verify(mMockRemoteCallbackList, times(1)).unregister(mRadioOffDelayListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mRadioOffDelayListener2);
    }

    @Test
    public void unsubscribeRadioOffDelayFail() throws RemoteException {
        mRadioOffDelaySubscription.unsubscribeRadioOffDelay(null);

        verifyZeroInteractions(mMockRemoteCallbackList);
    }
}

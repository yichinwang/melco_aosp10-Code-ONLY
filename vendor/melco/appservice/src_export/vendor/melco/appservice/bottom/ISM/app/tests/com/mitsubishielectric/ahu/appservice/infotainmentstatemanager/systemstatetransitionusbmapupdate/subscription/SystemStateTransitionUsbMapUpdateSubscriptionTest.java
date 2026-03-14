/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionUsbMapUpdateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SystemStateTransitionUsbMapUpdateSubscriptionTest {
    @Mock private RemoteCallbackList<ISystemStateTransitionUsbMapUpdateListener> mCallBackListMock;

    @Mock private ISystemStateTransitionUsbMapUpdateListener mListenerMock;

    @InjectMocks private SystemStateTransitionUsbMapUpdateSubscription mSubscription;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void onSystemStateTransitionUsbMapUpdate() throws RemoteException {
        when(mCallBackListMock.beginBroadcast()).thenReturn(1);
        when(mCallBackListMock.getBroadcastItem(0)).thenReturn(mListenerMock);

        mSubscription.subscribeSystemStateTransitionUsbMapUpdate(mListenerMock);
        mSubscription.notifyPowerButtonPressedUsbMapUpdate();

        verify(mCallBackListMock).register(mListenerMock);
        verify(mListenerMock).notifyPowerButtonPressedUsbMapUpdate();
    }

    @Test
    public void subscribeSystemStateTransitionUsbMapUpdateListenerIsNull() {
        mSubscription.subscribeSystemStateTransitionUsbMapUpdate(null);

        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionUsbMapUpdate() throws RemoteException {
        mSubscription.subscribeSystemStateTransitionUsbMapUpdate(mListenerMock);

        verify(mCallBackListMock).register(mListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionUsbMapUpdateListenerIsNull() {
        mSubscription.unsubscribeSystemStateTransitionUsbMapUpdate(null);

        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionUsbMapUpdate() {
        mSubscription.unsubscribeSystemStateTransitionUsbMapUpdate(mListenerMock);

        verify(mCallBackListMock).unregister(mListenerMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        when(mCallBackListMock.beginBroadcast()).thenReturn(1);
        when(mCallBackListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        doThrow(new RemoteException()).when(mListenerMock).notifyPowerButtonPressedUsbMapUpdate();

        mSubscription.subscribeSystemStateTransitionUsbMapUpdate(mListenerMock);
        mSubscription.notifyPowerButtonPressedUsbMapUpdate();

        verify(mCallBackListMock).register(mListenerMock);
        verify(mListenerMock).notifyPowerButtonPressedUsbMapUpdate();
    }
}

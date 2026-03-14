/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionFotaUpdateListener;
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
public class SystemStateTransitionFotaUpdateSubscriptionTest {
    @Mock private RemoteCallbackList<ISystemStateTransitionFotaUpdateListener> mCallBackListMock;

    @Mock private ISystemStateTransitionFotaUpdateListener mListenerMock;

    @InjectMocks private SystemStateTransitionFotaUpdateSubscription mSubscription;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void onSystemStateTransitionFotaUpdate() throws RemoteException {
        when(mCallBackListMock.beginBroadcast()).thenReturn(1);
        when(mCallBackListMock.getBroadcastItem(0)).thenReturn(mListenerMock);

        mSubscription.subscribeSystemStateTransitionFotaUpdate(mListenerMock);
        mSubscription.notifyPowerButtonPressedFotaUpdate();

        verify(mCallBackListMock).register(mListenerMock);
        verify(mListenerMock).notifyPowerButtonPressedFotaUpdate();
    }

    @Test
    public void subscribeSystemStateTransitionFotaUpdateListenerIsNull() {
        mSubscription.subscribeSystemStateTransitionFotaUpdate(null);

        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionFotaUpdate() throws RemoteException {
        mSubscription.subscribeSystemStateTransitionFotaUpdate(mListenerMock);

        verify(mCallBackListMock).register(mListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionFotaUpdateListenerIsNull() {
        mSubscription.unsubscribeSystemStateTransitionFotaUpdate(null);

        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionFotaUpdate() {
        mSubscription.unsubscribeSystemStateTransitionFotaUpdate(mListenerMock);

        verify(mCallBackListMock).unregister(mListenerMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        when(mCallBackListMock.beginBroadcast()).thenReturn(1);
        when(mCallBackListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        doThrow(new RemoteException()).when(mListenerMock).notifyPowerButtonPressedFotaUpdate();

        mSubscription.subscribeSystemStateTransitionFotaUpdate(mListenerMock);
        mSubscription.notifyPowerButtonPressedFotaUpdate();

        verify(mCallBackListMock).register(mListenerMock);
        verify(mListenerMock).notifyPowerButtonPressedFotaUpdate();
    }
}

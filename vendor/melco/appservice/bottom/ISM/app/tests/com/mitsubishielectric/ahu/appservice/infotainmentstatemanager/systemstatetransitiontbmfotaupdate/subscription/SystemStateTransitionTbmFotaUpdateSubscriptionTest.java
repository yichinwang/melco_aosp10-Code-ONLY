/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionTbmFotaUpdateListener;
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
public class SystemStateTransitionTbmFotaUpdateSubscriptionTest {
    @Mock private RemoteCallbackList<ISystemStateTransitionTbmFotaUpdateListener> mCallBackListMock;

    @Mock private ISystemStateTransitionTbmFotaUpdateListener mListenerMock;

    @InjectMocks private SystemStateTransitionTbmFotaUpdateSubscription mSubscription;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void onSystemStateTransitionTbmFotaUpdate() throws RemoteException {
        when(mCallBackListMock.beginBroadcast()).thenReturn(1);
        when(mCallBackListMock.getBroadcastItem(0)).thenReturn(mListenerMock);

        mSubscription.subscribeSystemStateTransitionTbmFotaUpdate(mListenerMock);
        mSubscription.notifyPowerButtonPressedTbmFotaUpdate();

        verify(mCallBackListMock).register(mListenerMock);
        verify(mListenerMock).notifyPowerButtonPressedTbmFotaUpdate();
    }

    @Test
    public void subscribeSystemStateTransitionTbmFotaUpdateListenerIsNull() {
        mSubscription.subscribeSystemStateTransitionTbmFotaUpdate(null);

        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionTbmFotaUpdate() throws RemoteException {
        mSubscription.subscribeSystemStateTransitionTbmFotaUpdate(mListenerMock);

        verify(mCallBackListMock).register(mListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionTbmFotaUpdateListenerIsNull() {
        mSubscription.unsubscribeSystemStateTransitionTbmFotaUpdate(null);

        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionTbmFotaUpdate() {
        mSubscription.unsubscribeSystemStateTransitionTbmFotaUpdate(mListenerMock);

        verify(mCallBackListMock).unregister(mListenerMock);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        when(mCallBackListMock.beginBroadcast()).thenReturn(1);
        when(mCallBackListMock.getBroadcastItem(0)).thenReturn(mListenerMock);
        doThrow(new RemoteException()).when(mListenerMock).notifyPowerButtonPressedTbmFotaUpdate();

        mSubscription.subscribeSystemStateTransitionTbmFotaUpdate(mListenerMock);
        mSubscription.notifyPowerButtonPressedTbmFotaUpdate();

        verify(mCallBackListMock).register(mListenerMock);
        verify(mListenerMock).notifyPowerButtonPressedTbmFotaUpdate();
    }
}

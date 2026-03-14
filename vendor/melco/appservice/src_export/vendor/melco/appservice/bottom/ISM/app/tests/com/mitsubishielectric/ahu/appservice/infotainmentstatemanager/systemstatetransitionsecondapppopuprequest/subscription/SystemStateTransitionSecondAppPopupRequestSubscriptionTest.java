/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionSecondAppPopupRequestListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SystemStateTransitionSecondAppPopupRequestSubscriptionTest {
    @Mock private ISystemStateTransitionSecondAppPopupRequestListener mListenerMock1;

    @Mock private ISystemStateTransitionSecondAppPopupRequestListener mListenerMock2;

    @Mock
    private RemoteCallbackList<ISystemStateTransitionSecondAppPopupRequestListener> mCallBackList;

    @InjectMocks private SystemStateTransitionSecondAppPopupRequestSubscription mSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        Whitebox.setInternalState(mSubscription, "mCallBackList", mCallBackList);
    }

    @Test
    public void notifyPowerButtonPressedOrDoorOpenedInTimed() throws RemoteException {
        when(mCallBackList.beginBroadcast()).thenReturn(2);
        when(mCallBackList.getBroadcastItem(0)).thenReturn(mListenerMock1);
        when(mCallBackList.getBroadcastItem(1)).thenReturn(mListenerMock2);

        mSubscription.notifyPowerButtonPressedOrDoorOpenedInTimed();

        verify(mListenerMock1).notifyPowerButtonPressedOrDoorOpenedInTimed();
        verify(mListenerMock2).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }

    @Test
    public void notifyPowerButtonPressedOrDoorOpenedInTimedRemoteException()
            throws RemoteException {
        when(mCallBackList.beginBroadcast()).thenReturn(2);
        when(mCallBackList.getBroadcastItem(0)).thenReturn(mListenerMock1);
        when(mCallBackList.getBroadcastItem(1)).thenReturn(mListenerMock2);
        doThrow(new RemoteException())
                .when(mListenerMock1)
                .notifyPowerButtonPressedOrDoorOpenedInTimed();
        doThrow(new RemoteException())
                .when(mListenerMock2)
                .notifyPowerButtonPressedOrDoorOpenedInTimed();

        mSubscription.notifyPowerButtonPressedOrDoorOpenedInTimed();

        verify(mListenerMock1).notifyPowerButtonPressedOrDoorOpenedInTimed();
        verify(mListenerMock2).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }

    @Test
    public void subscribeSystemStateTransitionSecondAppPopupRequest() {
        mSubscription.subscribeSystemStateTransitionSecondAppPopupRequest(mListenerMock1);

        verify(mCallBackList).register(mListenerMock1);
    }

    @Test
    public void subscribeSystemStateTransitionSecondAppPopupRequestListerIsNull() {
        mSubscription.subscribeSystemStateTransitionSecondAppPopupRequest(null);

        verify(mCallBackList, times(0)).register(mListenerMock1);
    }

    @Test
    public void unsubscribeSystemStateTransitionSecondAppPopupRequest() {
        mSubscription.unsubscribeSystemStateTransitionSecondAppPopupRequest(mListenerMock1);

        verify(mCallBackList).unregister(mListenerMock1);
    }

    @Test
    public void unsubscribeSystemStateTransitionSecondAppPopupRequestListenerIsNull() {
        mSubscription.unsubscribeSystemStateTransitionSecondAppPopupRequest(null);

        verify(mCallBackList, times(0)).unregister(mListenerMock1);
    }
}

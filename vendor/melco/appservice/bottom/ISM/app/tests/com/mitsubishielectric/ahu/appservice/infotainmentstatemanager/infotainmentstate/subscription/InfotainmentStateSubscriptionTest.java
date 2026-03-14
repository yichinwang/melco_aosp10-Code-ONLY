/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({MLog.class})
public class InfotainmentStateSubscriptionTest {
    @Mock private RemoteCallbackList<ISStateChangeListener> mCallbackListMock;

    @Mock private ISStateChangeListener mISStateChangeListener1Mock;

    @Mock private ISStateChangeListener mISStateChangeListener2Mock;

    @InjectMocks private InfotainmentStateSubscription mInfotainmentStateSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        Whitebox.setInternalState(
                mInfotainmentStateSubscription, "mCallbackList", mCallbackListMock);
    }

    @Test
    public void onStateChangedNotifyAllListeners() throws RemoteException {
        when(mCallbackListMock.beginBroadcast()).thenReturn(2);
        when(mCallbackListMock.getBroadcastItem(0)).thenReturn(mISStateChangeListener1Mock);
        when(mCallbackListMock.getBroadcastItem(1)).thenReturn(mISStateChangeListener2Mock);

        mInfotainmentStateSubscription.onStateChanged(EISState.Unknown);
        verify(mISStateChangeListener1Mock).onISStateChange(EISState.Unknown);
        verify(mISStateChangeListener2Mock).onISStateChange(EISState.Unknown);
    }

    @Test
    public void onStateChangedOnlyFinishBroadcast() {
        mInfotainmentStateSubscription.onStateChanged(EISState.Unknown);
        verifyZeroInteractions(mISStateChangeListener1Mock);
        verifyZeroInteractions(mISStateChangeListener2Mock);
    }

    @Test
    public void subscribeISState() throws RemoteException {
        mInfotainmentStateSubscription.subscribeISState(mISStateChangeListener1Mock);
        verify(mCallbackListMock).register(mISStateChangeListener1Mock);
        verify(mISStateChangeListener1Mock).onISStateChange(EISState.Unknown);
    }

    @Test
    public void subscribeISStateNew() throws RemoteException {
        mInfotainmentStateSubscription.subscribeISStateWoNotification(mISStateChangeListener1Mock);
        verify(mCallbackListMock).register(mISStateChangeListener1Mock);
        verify(mISStateChangeListener1Mock, never()).onISStateChange(any(EISState.class));
    }

    @Test
    public void subscribeISStateListenerIsNull() {
        mInfotainmentStateSubscription.subscribeISState(null);
        verifyZeroInteractions(mCallbackListMock);
        verifyZeroInteractions(mISStateChangeListener1Mock);
        verifyZeroInteractions(mISStateChangeListener2Mock);
    }

    @Test
    public void subscribeISStateNewListenerIsNull() {
        mInfotainmentStateSubscription.subscribeISStateWoNotification(null);
        verifyZeroInteractions(mCallbackListMock);
        verifyZeroInteractions(mISStateChangeListener1Mock);
        verifyZeroInteractions(mISStateChangeListener2Mock);
    }

    @Test
    public void unsubscribeISState() {
        mInfotainmentStateSubscription.unsubscribeISState(mISStateChangeListener1Mock);
        verify(mCallbackListMock).unregister(mISStateChangeListener1Mock);
    }

    @Test
    public void unsubscribeISStateListenerIsNull() {
        mInfotainmentStateSubscription.unsubscribeISState(null);
        verifyZeroInteractions(mCallbackListMock);
    }

    @Test
    public void getInfotainmentState() {
        assertEquals(EISState.Unknown, mInfotainmentStateSubscription.getInfotainmentState());
    }

    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mISStateChangeListener1Mock)
                .onISStateChange(EISState.Unknown);
        mInfotainmentStateSubscription.subscribeISState(mISStateChangeListener1Mock);
        verify(mISStateChangeListener1Mock).onISStateChange(EISState.Unknown);
    }
}

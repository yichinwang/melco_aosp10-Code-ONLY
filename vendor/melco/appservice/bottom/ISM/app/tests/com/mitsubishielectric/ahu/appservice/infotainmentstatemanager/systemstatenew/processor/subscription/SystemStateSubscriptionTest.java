/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSS_REM_CB_CALL_FAIL;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription.SystemStateSubscription;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SystemStateSubscription.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SystemStateSubscriptionTest {
    private static final String REMOTE_EXCEPTION_MSG = "remoteException";
    private static final ESystemState SYSTEM_STATE = ESystemState.FULL;
    private SystemStateSubscription mSystemStateSubscription;

    @Mock private ISystemStateListener mListener1Mock;

    @Mock private ISystemStateListener mListener2Mock;

    @Mock private RemoteCallbackList<ISystemStateListener> mCallbackListMock;

    @Mock private RemoteException mRemoteExceptionMock;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        when(mCallbackListMock.beginBroadcast()).thenReturn(2);
        when(mCallbackListMock.getBroadcastItem(0)).thenReturn(mListener1Mock);
        when(mCallbackListMock.getBroadcastItem(1)).thenReturn(mListener2Mock);
        when(mRemoteExceptionMock.getMessage()).thenReturn(REMOTE_EXCEPTION_MSG);
        mSystemStateSubscription = new SystemStateSubscription();
        Whitebox.setInternalState(mSystemStateSubscription, "mCallbackList", mCallbackListMock);
    }

    @Test
    public void onStateChanged() throws RemoteException {
        mSystemStateSubscription.onStateChanged(SYSTEM_STATE);

        assertEquals(SYSTEM_STATE, mSystemStateSubscription.getSystemState());

        verify(mListener1Mock).onSystemStateChange(SYSTEM_STATE);
        verify(mListener2Mock).onSystemStateChange(SYSTEM_STATE);
        verify(mCallbackListMock).finishBroadcast();
    }

    @Test
    public void onStateChanged_ListenerException() throws RemoteException {
        doThrow(mRemoteExceptionMock).when(mListener1Mock).onSystemStateChange(SYSTEM_STATE);

        mSystemStateSubscription.onStateChanged(SYSTEM_STATE);

        verify(mListener2Mock).onSystemStateChange(SYSTEM_STATE);
        verify(mCallbackListMock).finishBroadcast();

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(ISM_FUNCTION_ID, SSS_REM_CB_CALL_FAIL, REMOTE_EXCEPTION_MSG);
    }

    @Test
    public void subscribeSystemState() throws RemoteException {
        mSystemStateSubscription.subscribeSystemState(mListener1Mock);

        verify(mCallbackListMock).register(mListener1Mock);
        verify(mListener1Mock).onSystemStateChange(ESystemState.UNKNOWN);
    }

    @Test
    public void subscribeSystemStateNew() throws RemoteException {
        mSystemStateSubscription.subscribeSystemStateWoNotification(mListener1Mock);

        verify(mCallbackListMock).register(mListener1Mock);
        verify(mListener1Mock, never()).onSystemStateChange(any(ESystemState.class));
    }

    @Test
    public void subscribeSystemState_NullListener() {
        mSystemStateSubscription.subscribeSystemState(null);

        verifyNoMoreInteractions(mCallbackListMock);

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(ISM_FUNCTION_ID, SSS_NULL_OBJ_LISTENER_SUBS);
    }

    @Test
    public void subscribeSystemStateNew_NullListener() {
        mSystemStateSubscription.subscribeSystemStateWoNotification(null);

        verifyNoMoreInteractions(mCallbackListMock);

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(ISM_FUNCTION_ID, SSS_NULL_OBJ_LISTENER_SUBS);
    }

    @Test
    public void unsubscribeSystemState() {
        mSystemStateSubscription.unsubscribeSystemState(mListener1Mock);

        verify(mCallbackListMock).unregister(mListener1Mock);
    }

    @Test
    public void unsubscribeSystemState_NullListener() {
        mSystemStateSubscription.unsubscribeSystemState(null);

        verifyNoMoreInteractions(mCallbackListMock);

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(ISM_FUNCTION_ID, SSS_NULL_OBJ_LISTENER_UNSUBS);
    }
}

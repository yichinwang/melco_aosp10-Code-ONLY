/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.powermodemanagerlib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnect.managers.IPowerModeManager;
import com.fca.uconnect.managers.IPowerModeManager.FCAPowerStateCallback;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFcaPowerModeService;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFCAPowerStateCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Binder.class})
public class PowerModeManagerTest {

    private static final int USE_ANY_INT = -5;
    private static final int EXECUTED = 1;
    private static final int NOT_EXECUTED = 0;

    private static final int POPUP_TYPE_ID = 0;

    @Mock private IFcaPowerModeService mIFcaPowerModeServiceMock;
    @Mock private FCAPowerStateCallback mFcaPowerStateCallbackMock;

    @Captor ArgumentCaptor<IFCAPowerStateCallback> mIFcaPowerStateCallbackCaptor;

    private PowerModeManager mPowerModeManager;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mPowerModeManager = new PowerModeManager(mIFcaPowerModeServiceMock);
    }

    @Test
    public void REF_8423_UT_001_getManagerVersion() {
        assertEquals(mPowerModeManager.getManagerVersion(), IPowerModeManager.version);
    }

    @Test
    public void REF_8423_UT_002_setPopupState_success() throws Exception {
        when(mIFcaPowerModeServiceMock.setPopupState(anyInt(), anyInt())).thenReturn(true);

        assertTrue(mPowerModeManager.setPopupState(POPUP_TYPE_ID,
                IPowerModeManager.POPUP_STATE_INACTIVE));
    }

    @Test
    public void REF_8423_UT_003_setPopupState_unsuccess() throws Exception {
        when(mIFcaPowerModeServiceMock.setPopupState(anyInt(), anyInt())).thenReturn(false);

        assertFalse(mPowerModeManager.setPopupState(POPUP_TYPE_ID,
                IPowerModeManager.POPUP_STATE_INACTIVE));
    }

    @Test
    public void REF_8423_UT_004_setPopupState_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaPowerModeServiceMock).
                setPopupState(anyInt(), anyInt());

        assertFalse(mPowerModeManager.setPopupState(POPUP_TYPE_ID,
                IPowerModeManager.POPUP_STATE_INACTIVE));
    }

    @Test
    public void REF_8423_UT_005_registerPowerStateChange_success() throws Exception {
        when(mIFcaPowerModeServiceMock.registerPowerStateChange(any())).thenReturn(true);

        assertTrue(mPowerModeManager.registerPowerStateChange(mFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8423_UT_006_registerPowerStateChange_unsuccess() throws Exception {
        when(mIFcaPowerModeServiceMock.registerPowerStateChange(any())).thenReturn(false);

        assertFalse(mPowerModeManager.registerPowerStateChange(mFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8423_UT_007_registerPowerStateChange_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaPowerModeServiceMock).
                registerPowerStateChange(any());

        assertFalse(mPowerModeManager.registerPowerStateChange(mFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8423_UT_008_registerPowerStateChange_alreadyRegistered() throws Exception {
        registerCallback();

        assertFalse(mPowerModeManager.registerPowerStateChange(mFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8423_UT_009_registerPowerStateChange_callbackNull() throws Exception {
        when(mIFcaPowerModeServiceMock.registerPowerStateChange(any())).thenReturn(true);

        assertFalse(mPowerModeManager.registerPowerStateChange(null));
    }

    @Test
    public void REF_8423_UT_010_unregisterPowerStateChange_success() throws Exception {
        registerCallback();
        when(mIFcaPowerModeServiceMock.unregisterPowerStateChange(any())).thenReturn(true);

        assertTrue(mPowerModeManager.unregisterPowerStateChange(mFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8423_UT_011_unregisterPowerStateChange_unsuccess() throws Exception {
        registerCallback();
        when(mIFcaPowerModeServiceMock.unregisterPowerStateChange(any())).thenReturn(false);

        assertFalse(mPowerModeManager.unregisterPowerStateChange(mFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8423_UT_012_unregisterPowerStateChange_throwRemoteException() throws Exception {
        registerCallback();
        doThrow(RemoteException.class).when(mIFcaPowerModeServiceMock).
                unregisterPowerStateChange(any());

        assertFalse(mPowerModeManager.unregisterPowerStateChange(mFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8423_UT_013_unregisterPowerStateChange_noneRegisteredCallbacks()
            throws Exception {
        assertFalse(mPowerModeManager.unregisterPowerStateChange(mFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8423_UT_014_unregisterPowerStateChange_callbackNull() throws Exception {
        assertFalse(mPowerModeManager.unregisterPowerStateChange(null));
    }

    @Test
    public void REF_8423_UT_015_onStateChange_stateShutdown() throws Exception {
        IFCAPowerStateCallback callback = captureIFcaPowerStateCallback();

        callback.onStateChange(IPowerModeManager.STATE_PREPARE_SHUTDOWN);
        verifyOnStateChange(EXECUTED, IPowerModeManager.STATE_PREPARE_SHUTDOWN, EXECUTED);
    }

    @Test
    public void REF_8423_UT_016_onStateChange_stateSuspend() throws Exception {
        IFCAPowerStateCallback callback = captureIFcaPowerStateCallback();

        callback.onStateChange(IPowerModeManager.STATE_PREPARE_SUSPEND);
        verifyOnStateChange(EXECUTED, IPowerModeManager.STATE_PREPARE_SUSPEND, EXECUTED);
    }

    @Test
    public void REF_8423_UT_017_onStateChange_stateSuspend_throwRemoteException() throws Exception {
        IFCAPowerStateCallback callback = captureIFcaPowerStateCallback();
        doThrow(RemoteException.class).when(mIFcaPowerModeServiceMock).cancelTimer();

        callback.onStateChange(IPowerModeManager.STATE_PREPARE_SUSPEND);
        verifyOnStateChange(EXECUTED, IPowerModeManager.STATE_PREPARE_SUSPEND, EXECUTED);
    }

    @Test
    public void REF_8423_UT_018_onStateChange_otherState() throws Exception {
        final int invalidState = -1;
        IFCAPowerStateCallback callback = captureIFcaPowerStateCallback();

        callback.onStateChange(invalidState);
        verifyOnStateChange(EXECUTED, invalidState, NOT_EXECUTED);
    }

    @Test
    public void REF_8423_UT_019_onStateChange_noneRegisteredCallbacks() throws Exception {
        IFCAPowerStateCallback callback = captureIFcaPowerStateCallback();
        mPowerModeManager.unregisterPowerStateChange(mFcaPowerStateCallbackMock);

        callback.onStateChange(IPowerModeManager.STATE_PREPARE_SUSPEND);
        verifyOnStateChange(NOT_EXECUTED, USE_ANY_INT, NOT_EXECUTED);
    }

    private IFCAPowerStateCallback captureIFcaPowerStateCallback() throws Exception {
        registerCallback();
        verify(mIFcaPowerModeServiceMock).
                registerPowerStateChange(mIFcaPowerStateCallbackCaptor.capture());

        return mIFcaPowerStateCallbackCaptor.getValue();
    }

    private void registerCallback() throws Exception {
        when(mIFcaPowerModeServiceMock.registerPowerStateChange(any())).thenReturn(true);
        mPowerModeManager.registerPowerStateChange(mFcaPowerStateCallbackMock);
    }

    private void verifyOnStateChange(int numOnStateChange, int state, int numCancelTimer)
            throws Exception {
        verify(mFcaPowerStateCallbackMock, times(numOnStateChange)).
                onStateChange(state == USE_ANY_INT ? anyInt() : state);
        verify(mIFcaPowerModeServiceMock, times(numCancelTimer)).cancelTimer();
    }
}

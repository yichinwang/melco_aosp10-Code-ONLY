/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.lockoutlib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnect.managers.ILockoutManager;
import com.fca.uconnect.managers.ILockoutManager.FcaLockoutCallback;
import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutCallback;
import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutService;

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
import org.powermock.reflect.Whitebox;

import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Binder.class})
public class LockoutManagerTest {

    private final String CALLBACK_LIST_FIELD_NAME = "mFCALockoutCallbackList";

    @Mock private IFcaLockoutService mIFcaLockoutServiceMock;
    @Mock private FcaLockoutCallback mFcaLockoutCallbackMock;

    @Captor private ArgumentCaptor<IFcaLockoutCallback> mIFcaLockoutCallbackCaptor;

    private LockoutManager mLockoutManager;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.constructorsDeclaredIn(Binder.class));

        mLockoutManager = new LockoutManager(mIFcaLockoutServiceMock);
    }

    @Test
    public void REF_8425_UT_001_getManagerVersion() {
        assertEquals(mLockoutManager.getManagerVersion(), ILockoutManager.version);
    }

    @Test
    public void REF_8425_UT_002_getLockoutState_success() throws Exception {
        when(mIFcaLockoutServiceMock.getLockoutState()).thenReturn(true);

        assertTrue(mLockoutManager.getLockoutState());
    }

    @Test
    public void REF_8425_UT_003_getLockoutState_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaLockoutServiceMock).getLockoutState();

        assertFalse(mLockoutManager.getLockoutState());
    }

    @Test
    public void REF_8425_UT_004_registerLockoutListener_success() throws Exception {
        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);

        verify(mIFcaLockoutServiceMock).registerLockoutListener(any());
        Set<FcaLockoutCallback> callbacks =
                Whitebox.getInternalState(mLockoutManager, CALLBACK_LIST_FIELD_NAME);
        assertFalse(callbacks.isEmpty());
    }

    @Test
    public void REF_8425_UT_005_registerLockoutListener_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaLockoutServiceMock).registerLockoutListener(any());

        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);

        Set<FcaLockoutCallback> callbacks =
                Whitebox.getInternalState(mLockoutManager, CALLBACK_LIST_FIELD_NAME);
        assertTrue(callbacks.isEmpty());
    }

    @Test
    public void REF_8425_UT_006_registerLockoutListener_callbackAlreadyRegistered()
            throws Exception {
        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);
        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);

        verify(mIFcaLockoutServiceMock).registerLockoutListener(any());

        Set<FcaLockoutCallback> callbacks =
                Whitebox.getInternalState(mLockoutManager, CALLBACK_LIST_FIELD_NAME);
        assertEquals(callbacks.size(), 1);
    }

    @Test
    public void REF_8425_UT_007_registerLockoutListener_callbackIsNull() throws Exception {
        mLockoutManager.registerLockoutListener(null);

        verify(mIFcaLockoutServiceMock, never()).registerLockoutListener(any());

        Set<FcaLockoutCallback> callbacks =
                Whitebox.getInternalState(mLockoutManager, CALLBACK_LIST_FIELD_NAME);
        assertTrue(callbacks.isEmpty());
    }

    @Test
    public void REF_8425_UT_008_unregisterLockoutListener_success() throws Exception {
        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);
        mLockoutManager.unregisterLockoutListener(mFcaLockoutCallbackMock);

        verify(mIFcaLockoutServiceMock).unregisterLockoutListener(any());
    }

    @Test
    public void REF_8425_UT_009_unregisterLockoutListener_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaLockoutServiceMock).
                unregisterLockoutListener(any());

        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);
        mLockoutManager.unregisterLockoutListener(mFcaLockoutCallbackMock);
    }

    @Test
    public void REF_8425_UT_010_unregisterLockoutListener_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaLockoutServiceMock).
                unregisterLockoutListener(any());

        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);
        mLockoutManager.unregisterLockoutListener(mFcaLockoutCallbackMock);
    }

    @Test
    public void REF_8425_UT_011_unregisterLockoutListener_callbackWasRemovedButListStillNotEmpty()
            throws Exception {
        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);
        mLockoutManager.registerLockoutListener(mock(FcaLockoutCallback.class));

        mLockoutManager.unregisterLockoutListener(mFcaLockoutCallbackMock);

        verify(mIFcaLockoutServiceMock, never()).unregisterLockoutListener(any());
    }

    @Test
    public void REF_8425_UT_012_unregisterLockoutListener_noneRegisteredCallbacks()
            throws Exception {
        mLockoutManager.unregisterLockoutListener(mFcaLockoutCallbackMock);

        verify(mIFcaLockoutServiceMock, never()).unregisterLockoutListener(any());
    }

    @Test
    public void REF_8425_UT_013_unregisterLockoutListener_callbackIsNull() throws Exception {
        mLockoutManager.unregisterLockoutListener(null);

        verify(mIFcaLockoutServiceMock, never()).unregisterLockoutListener(any());
    }

    @Test
    public void REF_8425_UT_014_onLockoutStateChange() throws Exception {
        mLockoutManager.registerLockoutListener(mFcaLockoutCallbackMock);
        verify(mIFcaLockoutServiceMock).
                registerLockoutListener(mIFcaLockoutCallbackCaptor.capture());
        IFcaLockoutCallback callback = mIFcaLockoutCallbackCaptor.getValue();

        callback.onLockoutStateChange(true);

        verify(mFcaLockoutCallbackMock).onLockoutStateChange(true);
    }
}

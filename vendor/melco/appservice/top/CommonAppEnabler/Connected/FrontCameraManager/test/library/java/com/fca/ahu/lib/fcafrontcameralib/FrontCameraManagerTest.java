/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcafrontcameralib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnect.managers.IFrontCameraManager;
import com.fca.uconnect.managers.IFrontCameraManager.FcaIFrontCameraFailCallback;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaFrontCameraService;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaIFrontCameraFailCallback;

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
public class FrontCameraManagerTest {

    private final String CALLBACK_LIST_FIELD_NAME = "mFcaIFrontCameraFailCallbackList";

    @Mock private IFcaFrontCameraService mIFcaFrontCameraServiceMock;
    @Mock private FcaIFrontCameraFailCallback mFcaIFrontCameraFailCallbackMock;

    @Captor
    private ArgumentCaptor<IFcaIFrontCameraFailCallback> mIFcaIFrontCameraFailCallbackCaptor;

    private FrontCameraManager mFrontCameraManager;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mFrontCameraManager = new FrontCameraManager(mIFcaFrontCameraServiceMock);
    }

    @Test
    public void REF_19525_UT_001_getManagerVersion() {
        assertEquals(mFrontCameraManager.getManagerVersion(), IFrontCameraManager.version);
    }

    @Test
    public void REF_19525_UT_002_activateFrontCamera() throws Exception {
        when(mIFcaFrontCameraServiceMock.activateFrontCamera()).thenReturn(true);

        assertTrue(mFrontCameraManager.activateFrontCamera());
    }

    @Test
    public void REF_19525_UT_003_activateFrontCamera_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaFrontCameraServiceMock).activateFrontCamera();

        assertFalse(mFrontCameraManager.activateFrontCamera());
    }

    @Test
    public void REF_19525_UT_004_registerCameraChange_success() throws Exception {
        when(mIFcaFrontCameraServiceMock.registerCameraChange(any())).thenReturn(true);

        assertTrue(mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock));

        Set<FcaIFrontCameraFailCallback> callbacks =
                Whitebox.getInternalState(mFrontCameraManager, CALLBACK_LIST_FIELD_NAME);
        assertFalse(callbacks.isEmpty());
    }

    @Test
    public void REF_19525_UT_005_registerCameraChange_failed() throws Exception {
        when(mIFcaFrontCameraServiceMock.registerCameraChange(any())).thenReturn(false);

        assertFalse(mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock));

        Set<FcaIFrontCameraFailCallback> callbacks =
                Whitebox.getInternalState(mFrontCameraManager, CALLBACK_LIST_FIELD_NAME);
        assertTrue(callbacks.isEmpty());
    }

    @Test
    public void REF_19525_UT_006_registerCameraChange_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaFrontCameraServiceMock).
                registerCameraChange(any());

        assertFalse(mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock));

        Set<FcaIFrontCameraFailCallback> callbacks =
                Whitebox.getInternalState(mFrontCameraManager, CALLBACK_LIST_FIELD_NAME);
        assertTrue(callbacks.isEmpty());
    }

    @Test
    public void REF_19525_UT_007_registerCameraChange_alreadyRegistered() throws Exception {
        when(mIFcaFrontCameraServiceMock.registerCameraChange(any())).thenReturn(true);

        assertTrue(mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock));
        assertTrue(mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock));

        Set<FcaIFrontCameraFailCallback> callbacks =
                Whitebox.getInternalState(mFrontCameraManager, CALLBACK_LIST_FIELD_NAME);
        assertEquals(callbacks.size(), 1);
    }

    @Test
    public void REF_19525_UT_008_registerCameraChange_callbackNull() throws Exception {
        assertFalse(mFrontCameraManager.registerCameraChange(null));

        Set<FcaIFrontCameraFailCallback> callbacks =
                Whitebox.getInternalState(mFrontCameraManager, CALLBACK_LIST_FIELD_NAME);
        assertTrue(callbacks.isEmpty());
    }

    @Test
    public void REF_19525_UT_009_unregisterCameraChange_success() throws Exception {
        when(mIFcaFrontCameraServiceMock.registerCameraChange(any())).thenReturn(true);
        mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock);

        when(mIFcaFrontCameraServiceMock.unregisterCameraChange(any())).thenReturn(true);

        assertTrue(mFrontCameraManager.unregisterCameraChange(mFcaIFrontCameraFailCallbackMock));
    }

    @Test
    public void REF_19525_UT_010_unregisterCameraChange_failed() throws Exception {
        when(mIFcaFrontCameraServiceMock.registerCameraChange(any())).thenReturn(true);
        mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock);

        when(mIFcaFrontCameraServiceMock.unregisterCameraChange(any())).thenReturn(false);

        assertTrue(mFrontCameraManager.unregisterCameraChange(mFcaIFrontCameraFailCallbackMock));
    }

    @Test
    public void REF_19525_UT_011_unregisterCameraChange_throwRemoteException() throws Exception {
        when(mIFcaFrontCameraServiceMock.registerCameraChange(any())).thenReturn(true);
        mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock);

        doThrow(RemoteException.class).when(mIFcaFrontCameraServiceMock).
                unregisterCameraChange(any());

        assertTrue(mFrontCameraManager.unregisterCameraChange(mFcaIFrontCameraFailCallbackMock));
    }

    @Test
    public void REF_19525_UT_012_unregisterCameraChange_callbackNotRegistered() throws Exception {
        assertTrue(mFrontCameraManager.unregisterCameraChange(mFcaIFrontCameraFailCallbackMock));
    }

    @Test
    public void REF_19525_UT_013_unregisterCameraChange_callbackListNotEmpty() throws Exception {
        when(mIFcaFrontCameraServiceMock.registerCameraChange(any())).thenReturn(true);
        mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock);
        mFrontCameraManager.registerCameraChange(mock(FcaIFrontCameraFailCallback.class));

        assertTrue(mFrontCameraManager.unregisterCameraChange(mFcaIFrontCameraFailCallbackMock));
    }

    @Test
    public void REF_19525_UT_014_unregisterCameraChange_callbackIsNull() throws Exception {
        assertFalse(mFrontCameraManager.unregisterCameraChange(null));
    }

    @Test
    public void REF_19525_UT_015_onActivateFrontCameraFailed() throws Exception {
        when(mIFcaFrontCameraServiceMock.registerCameraChange(any())).thenReturn(true);
        mFrontCameraManager.registerCameraChange(mFcaIFrontCameraFailCallbackMock);
        verify(mIFcaFrontCameraServiceMock).
                registerCameraChange(mIFcaIFrontCameraFailCallbackCaptor.capture());
        IFcaIFrontCameraFailCallback callback = mIFcaIFrontCameraFailCallbackCaptor.getValue();

        callback.onActivateFrontCameraFailed();

        verify(mFcaIFrontCameraFailCallbackMock).onActivateFrontCameraFailed();
    }
}

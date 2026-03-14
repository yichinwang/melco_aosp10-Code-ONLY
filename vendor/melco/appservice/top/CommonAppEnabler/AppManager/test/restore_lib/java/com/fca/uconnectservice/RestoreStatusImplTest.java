/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnectservice.IRestoreStatus;
import com.fca.uconnectservice.IRestoreStatusCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(fullyQualifiedNames = {"com.fca.uconnectservice.RestoreStatusImpl*"},
        value = {Binder.class})
@SuppressStaticInitializationFor({"com.fca.uconnectservice.RestoreStatusNotifier"})
@RunWith(PowerMockRunner.class)
public class RestoreStatusImplTest {

    @Mock private IRestoreStatusCallback mIRestoreStatusCallbackMock;
    @Mock private RestoreStatusNotifier mRestoreStatusNotifierMock;
    @Mock private RestoreStatus mRestoreStatusMock;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        whenNew(RestoreStatusNotifier.class).withAnyArguments().
                thenReturn(mRestoreStatusNotifierMock);
        whenNew(RestoreStatus.class).withAnyArguments().thenReturn(mRestoreStatusMock);
    }

    @Test
    public void REF_30712_UT_001_getBinder() {
        assertNotNull(new RestoreStatusImpl().getBinder());
    }

    @Test
    public void REF_30712_UT_002_registerCallback_true() throws Exception {
        IRestoreStatus.Stub binder = (IRestoreStatus.Stub)new RestoreStatusImpl().getBinder();

        when(mRestoreStatusMock.getRestoreStatus()).thenReturn(true);

        binder.registerCallback(mIRestoreStatusCallbackMock);

        verifyRegisterCallback(true);
    }

    @Test
    public void REF_30712_UT_003_registerCallback_false() throws Exception {
        IRestoreStatus.Stub binder = (IRestoreStatus.Stub)new RestoreStatusImpl().getBinder();

        when(mRestoreStatusMock.getRestoreStatus()).thenReturn(false);

        binder.registerCallback(mIRestoreStatusCallbackMock);

        verifyRegisterCallback(false);
    }

    @Test
    public void REF_30712_UT_004_registerCallback_remoteException() throws Exception {
        IRestoreStatus.Stub binder = (IRestoreStatus.Stub)new RestoreStatusImpl().getBinder();

        when(mRestoreStatusMock.getRestoreStatus()).thenReturn(true);
        doThrow(RemoteException.class).when(mIRestoreStatusCallbackMock).
                restoreComplete(true);

        binder.registerCallback(mIRestoreStatusCallbackMock);
    }

    @Test
    public void REF_30712_UT_005_unregisterCallback() throws Exception {
        IRestoreStatus.Stub binder = (IRestoreStatus.Stub)new RestoreStatusImpl().getBinder();

        binder.unregisterCallback(mIRestoreStatusCallbackMock);

        verify(mRestoreStatusNotifierMock).unregisterCallback(mIRestoreStatusCallbackMock);
    }

    @Test
    public void REF_30712_UT_006_registerCallback_null() throws Exception {
        IRestoreStatus.Stub binder = (IRestoreStatus.Stub)new RestoreStatusImpl().getBinder();

        binder.registerCallback(null);

        verifyNeverRegisterCallback();
    }

    @Test
    public void REF_30712_UT_007_unregisterCallback_null() throws Exception {
        IRestoreStatus.Stub binder = (IRestoreStatus.Stub)new RestoreStatusImpl().getBinder();

        binder.unregisterCallback(null);

        verify(mRestoreStatusNotifierMock, never()).unregisterCallback(any());
    }

    private void verifyRegisterCallback(boolean restoreStatus) throws Exception {
        verify(mRestoreStatusNotifierMock).registerCallback(mIRestoreStatusCallbackMock);
        verify(mIRestoreStatusCallbackMock).restoreComplete(restoreStatus);
    }

    private void verifyNeverRegisterCallback() throws Exception {
        verify(mRestoreStatusNotifierMock, never()).registerCallback(any());
        verify(mIRestoreStatusCallbackMock, never()).restoreComplete(anyBoolean());
    }
}

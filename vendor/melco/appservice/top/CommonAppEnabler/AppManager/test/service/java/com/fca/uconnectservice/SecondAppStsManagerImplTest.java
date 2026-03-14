/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.os.Binder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        ApplicationManager.class,
        AppManagerService.class,
        Binder.class,
        MLog.class,
        RemoteCallbackList.class,
        RemoteCallbacks.class,
        Utils.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class SecondAppStsManagerImplTest {

    private RemoteCallbacks mRemoteCallbacksMock;

    private ApplicationManager mApplicationManagerMock;

    private ISecondAppStsCallback mCallbackMock;

    private ISecondAppStsManager mManager;

    @Before
    public void createInstance() {
        suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        suppress(MemberMatcher.everythingDeclaredIn(RemoteCallbackList.class));

        mockStatic(MLog.class);
        mockStatic(RemoteCallbacks.class);
        mockStatic(ApplicationManager.class);
        mockStatic(AppManagerService.class);
        mockStatic(Utils.class);

        mRemoteCallbacksMock = mock(RemoteCallbacks.class);
        mApplicationManagerMock = mock(ApplicationManager.class);
        mCallbackMock = mock(ISecondAppStsCallback.class);

        when(RemoteCallbacks.getInstance()).thenReturn(mRemoteCallbacksMock);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);
        when(AppManagerService.getContext()).thenReturn(mock(Context.class));
        when(Utils.getCallingPackage(any())).thenReturn("");

        mManager = (ISecondAppStsManager) new SecondAppStsManagerImpl().getBinder();
    }

    @Test
    public void REF_28108_UT_001_registerSecondAppStsListener() throws RemoteException {
        mManager.registerSecondAppStsListener(mCallbackMock);

        verify(mRemoteCallbacksMock).registerCallback(mCallbackMock);
        verify(mApplicationManagerMock).sendToSubscribers();
    }

    @Test
    public void REF_28108_UT_002_registerSecondAppStsListener_nulled_cb() throws RemoteException {
        mManager.registerSecondAppStsListener(null);

        verify(mRemoteCallbacksMock, never()).registerCallback(mCallbackMock);
        verify(mApplicationManagerMock, never()).sendToSubscribers();
    }

    @Test
    public void REF_28108_UT_003_unregisterSecondAppStsListener() throws RemoteException {
        mManager.unregisterSecondAppStsListener(mCallbackMock);

        verify(mRemoteCallbacksMock).unregisterCallback(mCallbackMock);
    }

    @Test
    public void REF_28108_UT_004_unregisterSecondAppStsListener_nulled_cb() throws RemoteException {
        mManager.unregisterSecondAppStsListener(null);

        verify(mRemoteCallbacksMock, never()).unregisterCallback(mCallbackMock);
    }

    @Test
    public void REF_28108_UT_005_registerSecondAppStsListener_same_cb_twice()
            throws RemoteException {
        mManager.registerSecondAppStsListener(mCallbackMock);
        mManager.registerSecondAppStsListener(mCallbackMock);

        verify(mRemoteCallbacksMock, times(2)).registerCallback(mCallbackMock);
    }

    @Test
    public void REF_28108_UT_006_unregisterSecondAppStsListener_same_cb_twice()
            throws RemoteException {
        mManager.unregisterSecondAppStsListener(mCallbackMock);
        mManager.unregisterSecondAppStsListener(mCallbackMock);

        verify(mRemoteCallbacksMock, times(2)).unregisterCallback(mCallbackMock);
    }

}

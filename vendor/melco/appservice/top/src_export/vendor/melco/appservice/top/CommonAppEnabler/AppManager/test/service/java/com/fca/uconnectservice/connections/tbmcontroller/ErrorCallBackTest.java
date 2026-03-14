/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmcontroller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

// The fully qualified names are required for preparation for testing
// the internal anonymous class in the ErrorCallBack class.
@PrepareForTest(fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.applicationmanager.ApplicationManager",
        "com.fca.uconnectservice.connections.tbmcontroller.ErrorCallBack*",
        "android.os.Binder"})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class ErrorCallBackTest {

    private IErrorCallBack mIErrorCallBack;

    private ApplicationManager mApplicationManagerMock;

    // There are no named constants for the following fields in the TBMController.
    // The values for the following fields has been collected from
    // com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice#BubFailStsToInt
    private final static int BUB_FAIL_STATUS_NO_FAIL = 0;

    private final static int BUB_FAIL_STATUS_MAINTENANCE_FAIL = 1;

    private final static int BUB_FAIL_STATUS_DOWN_FAIL = 2;

    @Before
    public void createInstance() throws Exception {
        mockStatic(ApplicationManager.class);
        mApplicationManagerMock = mock(ApplicationManager.class);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);

        mockStatic(MLog.class);

        // Suppress unwanted invocations of native methods in the android.os.Binder which is extended by
        // the com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack.Stub while
        // IErrorCallBack.Stub is a parent for the object returned by ErrorCallBack#getCallback (i.e. the ErrorCallBack which is
        // on test here)
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mIErrorCallBack = new ErrorCallBack().getCallback();
    }

    @Test
    public void REF_30797_UT_001_onBUBFailStsChanged_BUB_FAIL_STATUS_NO_FAIL() throws RemoteException {
        mIErrorCallBack.onBUBFailStsChanged(BUB_FAIL_STATUS_NO_FAIL);
    }

    @Test
    public void REF_30797_UT_002_onBUBFailStsChanged_BUB_FAIL_STATUS_MAINTENANCE_FAIL() throws RemoteException {
        mIErrorCallBack.onBUBFailStsChanged(BUB_FAIL_STATUS_MAINTENANCE_FAIL);
    }

    @Test
    public void REF_30797_UT_003_onBUBFailStsChanged_BUB_FAIL_STATUS_DOWN_FAIL() throws RemoteException {
        mIErrorCallBack.onBUBFailStsChanged(BUB_FAIL_STATUS_DOWN_FAIL);
    }

    @Test
    public void REF_30797_UT_004_onGPSFailStsChanged_true() throws RemoteException {
        mIErrorCallBack.onGPSFailStsChanged(true);
    }

    @Test
    public void REF_30797_UT_005_onGPSFailStsChanged_false() throws RemoteException {
        mIErrorCallBack.onGPSFailStsChanged(false);
    }

    @Test
    public void REF_30797_UT_006_onEcallFailStsChanged_false() throws RemoteException {
        mIErrorCallBack.onEcallFailStsChanged(false);

        verify(mApplicationManagerMock).setECALL_ERR(false);
    }

    @Test
    public void REF_30797_UT_007_onEcallFailStsChanged_true() throws RemoteException {
        mIErrorCallBack.onEcallFailStsChanged(true);

        verify(mApplicationManagerMock).setECALL_ERR(true);
    }

    @Test
    public void REF_30797_UT_008_onWiFiFailStsChanged_true() throws RemoteException {
        mIErrorCallBack.onWiFiFailStsChanged(true);

        verify(mApplicationManagerMock).setWIFI_ERR(true);
    }

    @Test
    public void REF_30797_UT_009_onWiFiFailStsChanged_false() throws RemoteException {
        mIErrorCallBack.onWiFiFailStsChanged(false);

        verify(mApplicationManagerMock).setWIFI_ERR(false);
    }

    @Test
    public void REF_30797_UT_010_onSystemFailStsChanged_true() throws RemoteException {
        mIErrorCallBack.onSystemFailStsChanged(true);

        verify(mApplicationManagerMock).setSYSTEM_ERR(true);
    }

    @Test
    public void REF_30797_UT_010_onSystemFailStsChanged_false() throws RemoteException {
        mIErrorCallBack.onSystemFailStsChanged(false);

        verify(mApplicationManagerMock).setSYSTEM_ERR(false);
    }
}

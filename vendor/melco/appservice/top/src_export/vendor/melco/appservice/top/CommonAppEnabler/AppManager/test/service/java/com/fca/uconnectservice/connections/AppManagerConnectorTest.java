/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.RemoteException;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.connections.tbmfota.TbmFotaManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@PrepareForTest({MLog.class, AppManagerConnector.class, TbmControllerManager.class,
        ApplicationManager.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class AppManagerConnectorTest {

    @Mock private TbmControllerManager mTbmControllerManagerMock;
    @Mock private ApplicationManager mApplicationManagerMock;
    @Mock private TbmFotaManager mTbmFotaManagerMock;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);

        whenNew(TbmFotaManager.class).withAnyArguments().thenReturn(mTbmFotaManagerMock);
        whenNew(TbmControllerManager.class).withAnyArguments().
                thenReturn(mTbmControllerManagerMock);
    }

    @After
    public void resetInternalState() {
        Whitebox.setInternalState(
                AppManagerConnector.getInstance(), "mIsCallChangeRegistered", false);
        Whitebox.setInternalState(
                AppManagerConnector.getInstance(), "mIsErrorChangeRegistered", false);
        Whitebox.setInternalState(
                AppManagerConnector.getInstance(), "mStatusesSet", false);
    }

    @Test
    public void REF_30526_UT_001_getInstance() {
        assertNotNull(AppManagerConnector.getInstance());
    }

    @Test
    public void REF_30526_UT_002_registerTbmCallbacks_success() throws Exception {
        mockApplicationManagerInstance();
        setupTbmCallbacksRegistered();

        when(mTbmControllerManagerMock.getWiFiFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getSystemFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getEcallFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getCurrentECallStatus()).thenReturn(false);

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsRegistered(AppManagerConstants.AVAILABLE);
    }

    @Test
    public void REF_30526_UT_003_registerTbmCallbacks_wifiError() throws Exception {
        mockApplicationManagerInstance();
        setupTbmCallbacksRegistered();

        when(mTbmControllerManagerMock.getWiFiFailSts()).thenReturn(true);
        when(mTbmControllerManagerMock.getSystemFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getEcallFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getCurrentECallStatus()).thenReturn(false);

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsRegistered(AppManagerConstants.WIFI_ERR);
    }

    @Test
    public void REF_30526_UT_004_registerTbmCallbacks_systemError() throws Exception {
        mockApplicationManagerInstance();
        setupTbmCallbacksRegistered();

        when(mTbmControllerManagerMock.getWiFiFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getSystemFailSts()).thenReturn(true);
        when(mTbmControllerManagerMock.getEcallFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getCurrentECallStatus()).thenReturn(false);

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsRegistered(AppManagerConstants.SYSTEM_ERR);
    }

    @Test
    public void REF_30526_UT_005_registerTbmCallbacks_ecallError() throws Exception {
        mockApplicationManagerInstance();
        setupTbmCallbacksRegistered();

        when(mTbmControllerManagerMock.getWiFiFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getSystemFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getEcallFailSts()).thenReturn(true);
        when(mTbmControllerManagerMock.getCurrentECallStatus()).thenReturn(false);

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsRegistered(AppManagerConstants.ECALL_ERR);
    }

    @Test
    public void REF_30526_UT_006_registerTbmCallbacks_ecallActive() throws Exception {
        mockApplicationManagerInstance();
        setupTbmCallbacksRegistered();

        when(mTbmControllerManagerMock.getWiFiFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getSystemFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getEcallFailSts()).thenReturn(false);
        when(mTbmControllerManagerMock.getCurrentECallStatus()).thenReturn(true);

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsRegistered(AppManagerConstants.ECALL_ACTIVE);
    }

    @Test
    public void REF_30526_UT_007_registerTbmCallbacks_getWifiFailSts_remoteException()
            throws Exception {
        mockApplicationManagerInstance();
        setupTbmCallbacksRegistered();

        doThrow(RemoteException.class).when(mTbmControllerManagerMock).getWiFiFailSts();

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsRegistered(AppManagerConstants.AVAILABLE);
    }

    @Test
    public void REF_30526_UT_008_registerTbmCallbacks_getWifiFailSts_securityException()
            throws Exception {
        mockApplicationManagerInstance();
        setupTbmCallbacksRegistered();

        doThrow(SecurityException.class).when(mTbmControllerManagerMock).getWiFiFailSts();

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsRegistered(AppManagerConstants.AVAILABLE);
    }

    @Test
    public void REF_30526_UT_009_registerTbmCallbacks_notConnected() throws Exception {
        mockApplicationManagerInstance();

        when(mTbmControllerManagerMock.isConnected()).thenReturn(false);

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsNotRegistered();
    }

    @Test
    public void REF_30526_UT_010_registerTbmCallbacks_callChangeNotRegistered() throws Exception {
        mockApplicationManagerInstance();

        when(mTbmControllerManagerMock.isConnected()).thenReturn(true);
        when(mTbmControllerManagerMock.registerCallChange()).thenReturn(false);

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsNotRegistered();
    }

    @Test
    public void REF_30526_UT_011_registerTbmCallbacks_errorChangeNotRegistered() throws Exception {
        mockApplicationManagerInstance();

        when(mTbmControllerManagerMock.isConnected()).thenReturn(true);
        when(mTbmControllerManagerMock.registerCallChange()).thenReturn(true);
        when(mTbmControllerManagerMock.registerErrorChange()).thenReturn(false);

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsNotRegistered();
    }

    @Test
    public void REF_30526_UT_012_registerTbmCallbacks_alreadyRegisterd() throws Exception {
        mockApplicationManagerInstance();
        setupTbmCallbacksRegistered();

        AppManagerConnector.getInstance().registerTbmCallbacks();
        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsRegistered(AppManagerConstants.AVAILABLE);
    }

    @Test
    public void REF_30526_UT_013_registerTbmCallbacks_remoteException() throws Exception {
        mockApplicationManagerInstance();

        when(mTbmControllerManagerMock.isConnected()).thenReturn(true);
        doThrow(RemoteException.class).when(mTbmControllerManagerMock).registerCallChange();

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsNotRegistered();
    }

    @Test
    public void REF_30526_UT_014_registerTbmCallbacks_securityException() throws Exception {
        mockApplicationManagerInstance();

        when(mTbmControllerManagerMock.isConnected()).thenReturn(true);
        doThrow(SecurityException.class).when(mTbmControllerManagerMock).registerCallChange();

        AppManagerConnector.getInstance().registerTbmCallbacks();

        verifyTbmCallbackIsNotRegistered();
    }

    @Test
    public void REF_30526_UT_015_unregisterTbmCallbacks_success() throws Exception {
        when(mTbmControllerManagerMock.isConnected()).thenReturn(true);

        AppManagerConnector.getInstance().unregisterTbmCallbacks();

        verifyTbmCallbackIsUnregistered();
    }

    @Test
    public void REF_30526_UT_016_unregisterTbmCallbacks_notConnected() throws Exception {
        when(mTbmControllerManagerMock.isConnected()).thenReturn(false);

        AppManagerConnector.getInstance().unregisterTbmCallbacks();

        verifyTbmCallbackIsNotUnregistered();
    }

    @Test
    public void REF_30526_UT_017_unregisterTbmCallbacks_exception() throws Exception {
        when(mTbmControllerManagerMock.isConnected()).thenReturn(true);

        doThrow(RemoteException.class).when(mTbmControllerManagerMock).unregisterCallChange();
        AppManagerConnector.getInstance().unregisterTbmCallbacks();

        doThrow(SecurityException.class).when(mTbmControllerManagerMock).unregisterCallChange();
        AppManagerConnector.getInstance().unregisterTbmCallbacks();
    }

    @Test
    public void REF_30526_UT_018_registerTbmFotaCallback_success() throws Exception {
        when(mTbmFotaManagerMock.isConnected()).thenReturn(true);

        AppManagerConnector.getInstance().registerTbmFotaCallback();

        verify(mTbmFotaManagerMock).registerAsyncConnection();
    }

    @Test
    public void REF_30526_UT_019_registerTbmFotaCallback_notConnected() throws Exception {
        when(mTbmFotaManagerMock.isConnected()).thenReturn(false);

        AppManagerConnector.getInstance().registerTbmFotaCallback();

        verify(mTbmFotaManagerMock, never()).registerAsyncConnection();
    }

    @Test
    public void REF_30526_UT_020_registerTbmFotaCallback_throwException() throws Exception {
        when(mTbmFotaManagerMock.isConnected()).thenReturn(true);

        doThrow(RemoteException.class).when(mTbmFotaManagerMock).registerAsyncConnection();
        AppManagerConnector.getInstance().registerTbmFotaCallback();

        doThrow(SecurityException.class).when(mTbmFotaManagerMock).registerAsyncConnection();
        AppManagerConnector.getInstance().registerTbmFotaCallback();
    }

    @Test
    public void REF_30526_UT_021_unregisterTbmFotaCallback_success() throws Exception {
        when(mTbmFotaManagerMock.isConnected()).thenReturn(true);

        AppManagerConnector.getInstance().unregisterTbmFotaCallback();

        verify(mTbmFotaManagerMock).unRegisterAsyncConnection();
    }

    @Test
    public void REF_30526_UT_022_unregisterTbmFotaCallback_notConnected() throws Exception {
        when(mTbmFotaManagerMock.isConnected()).thenReturn(false);

        AppManagerConnector.getInstance().unregisterTbmFotaCallback();

        verify(mTbmFotaManagerMock, never()).unRegisterAsyncConnection();
    }

    @Test
    public void REF_30526_UT_023_unregisterTbmFotaCallback_throwException() throws Exception {
        when(mTbmFotaManagerMock.isConnected()).thenReturn(true);

        doThrow(RemoteException.class).when(mTbmFotaManagerMock).unRegisterAsyncConnection();
        AppManagerConnector.getInstance().unregisterTbmFotaCallback();

        doThrow(SecurityException.class).when(mTbmFotaManagerMock).unRegisterAsyncConnection();
        AppManagerConnector.getInstance().unregisterTbmFotaCallback();
    }

    private void setupTbmCallbacksRegistered() throws Exception {
        when(mTbmControllerManagerMock.isConnected()).thenReturn(true);
        when(mTbmControllerManagerMock.registerCallChange()).thenReturn(true);
        when(mTbmControllerManagerMock.registerErrorChange()).thenReturn(true);
    }

    private void mockApplicationManagerInstance() {
        mockStatic(ApplicationManager.class);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);
    }

    private void verifyTbmCallbackIsRegistered(int status) {
        verify(mApplicationManagerMock).setInitialStatus(status);
        verify(mApplicationManagerMock).setInitialStatusToApps();
    }

    private void verifyTbmCallbackIsNotRegistered() {
        verify(mApplicationManagerMock, never()).setInitialStatus(anyInt());
        verify(mApplicationManagerMock, never()).setInitialStatusToApps();
    }

    private void verifyTbmCallbackIsUnregistered() throws Exception {
        verify(mTbmControllerManagerMock).unregisterCallChange();
        verify(mTbmControllerManagerMock).unregisterErrorChange();
    }

    private void verifyTbmCallbackIsNotUnregistered() throws Exception {
        verify(mTbmControllerManagerMock, never()).unregisterCallChange();
        verify(mTbmControllerManagerMock, never()).unregisterErrorChange();
    }
}

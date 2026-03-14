/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.integrationtest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmdCallback;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.IAudioModeManagerService;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    IEpmDaemon.class,
    VehicleConfigManager.class,
    VehiclePowerServiceManager.class,
    ExtNetworkManager.class,
    ExtSrvManager.class,
    ServiceLog.class,
    EndPointManagerService.class,
    EndPointManagerServiceImpl.class,
    Entity.class,
    EndPointStatusHolder.class,
    LinkEventHandler.class,
    EpmdCallback.class,
})
public class VpsmCommandsListenerIntegrationTest {
    private static final int CALL_TIMEOUT = 100;
    private EpmsTestEnvironment mEpmsTestEnvironment;

    @Before
    public void setUp() throws Exception {
        mEpmsTestEnvironment = new EpmsTestEnvironment();
        mEpmsTestEnvironment.prepare();
        mEpmsTestEnvironment.startService();
        mEpmsTestEnvironment.waitForVpsListener();
    }

    @Test
    public void onAppStart() throws Exception {
        mEpmsTestEnvironment.getVpsListener().onAppStart();

        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        InOrder inOrder = inOrder(epmDaemonMock);
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopHealthCheck();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopDiagRead();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disconnect();
    }

    @Test
    public void onAppStartSubscribeEnsListenerFailed() throws Exception {
        final String AVB_LINK_NAME = "eth_link";
        when(mEpmsTestEnvironment
                        .getExtNetworkManager()
                        .registerLinkEventListener(
                                any(), eq(new EntityQuery().eqName(AVB_LINK_NAME))))
                .thenReturn(ResultCode.RC_ERROR.getCode());
        mEpmsTestEnvironment.getVpsListener().onAppStart();
        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        verify(epmDaemonMock, never()).stopHealthCheck();
        verify(epmDaemonMock, never()).stopDiagRead();
        verify(epmDaemonMock, never()).disconnect();
    }

    @Test
    public void onAppRestart() throws Exception {
        mEpmsTestEnvironment.getVpsListener().onAppRestart();
        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();

        InOrder inOrder = inOrder(epmDaemonMock);
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopHealthCheck();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopDiagRead();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disconnect();
    }

    @Test
    public void onAppRestartSubscribeEnsListenerFailed() throws Exception {
        final String AVB_LINK_NAME = "eth_link";
        when(mEpmsTestEnvironment
                        .getExtNetworkManager()
                        .registerLinkEventListener(
                                any(), eq(new EntityQuery().eqName(AVB_LINK_NAME))))
                .thenReturn(ResultCode.RC_ERROR.getCode());
        mEpmsTestEnvironment.getVpsListener().onAppStart();
        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        verify(epmDaemonMock, never()).stopHealthCheck();
        verify(epmDaemonMock, never()).stopDiagRead();
        verify(epmDaemonMock, never()).disconnect();
    }

    @Test
    public void onAppResume() throws Exception {

        mEpmsTestEnvironment.getVpsListener().onAppResume();
        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();

        InOrder inOrder = inOrder(epmDaemonMock);
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopHealthCheck();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopDiagRead();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disconnect();
    }

    @Test
    public void onAppResumeSubscribeEnsListenerFailed() throws Exception {
        final String AVB_LINK_NAME = "eth_link";
        when(mEpmsTestEnvironment
                        .getExtNetworkManager()
                        .registerLinkEventListener(
                                any(), eq(new EntityQuery().eqName(AVB_LINK_NAME))))
                .thenReturn(ResultCode.RC_ERROR.getCode());
        mEpmsTestEnvironment.getVpsListener().onAppResume();
        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        verify(epmDaemonMock, never()).stopHealthCheck();
        verify(epmDaemonMock, never()).stopDiagRead();
        verify(epmDaemonMock, never()).disconnect();
    }

    @Test
    public void onAppStop() throws Exception {
        mEpmsTestEnvironment.notifyAppStart();

        mEpmsTestEnvironment.getVpsListener().onAppStop();

        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        VehiclePowerServiceManager vpm = mEpmsTestEnvironment.getVpm();

        InOrder inOrder = inOrder(epmDaemonMock, vpm);
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopUpdate();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopHealthCheck();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopDiagRead();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disconnect();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disableEndpoint();
        inOrder.verify(vpm).stopCompleteApp(anyString());
    }

    @Test
    public void onAppStopDuringUpdate() throws Exception {
        mEpmsTestEnvironment.notifyAppStart();
        mEpmsTestEnvironment.waitForStartComplete();
        mEpmsTestEnvironment.waitForEnsListener();

        mEpmsTestEnvironment.waitForFotaUpdateRequestHandler();

        mEpmsTestEnvironment
                .getUpdateRequestHandler()
                .update("test", mock(IUpdateResultCallback.class));
        mEpmsTestEnvironment.getVpsListener().onAppStop();

        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        IAudioModeManagerService ammServiceMock = mEpmsTestEnvironment.getAudioModeManagerService();
        VehiclePowerServiceManager vpm = mEpmsTestEnvironment.getVpm();

        InOrder inOrder = inOrder(epmDaemonMock, ammServiceMock, vpm);
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopHealthCheck();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopDiagRead();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disconnect();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).enableEndpoint();
        inOrder.verify(vpm).stopCompleteApp(anyString());
    }

    @Test
    public void onAppStopDuringAudio() throws Exception {
        final int START_STREAM = 0;
        final int STOP_STREAM = 1;
        mEpmsTestEnvironment = new EpmsTestEnvironment();
        mEpmsTestEnvironment.prepare();
        mEpmsTestEnvironment.startEpms();

        mEpmsTestEnvironment.getAmmListener().onEndPointStreamChangeAction(START_STREAM);

        mEpmsTestEnvironment.getVpsListener().onAppStop();
        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        InOrder inOrder = inOrder(epmDaemonMock);
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopHealthCheck();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopDiagRead();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disconnect();
    }
}

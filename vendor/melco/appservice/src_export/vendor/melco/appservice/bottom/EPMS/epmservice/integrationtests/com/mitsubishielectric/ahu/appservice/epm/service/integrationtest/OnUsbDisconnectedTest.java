/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.integrationtest;

import static com.mitsubishielectric.ahu.appservice.epm.service.integrationtest.EpmServiceStartupIntegrationTest.CALL_TIMEOUT;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.timeout;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.lib.epm.EFwVersionRequestResult;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.IAudioModeManagerService;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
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
    EndPointStatusHolder.class,
    IEpmDaemonAdapter.class,
    EpmDaemonAdapter.class,
    Entity.class,
    EpmdCallback.class,
    LinkEventHandler.class
})
public class OnUsbDisconnectedTest {
    private EpmsTestEnvironment mEpmsTestEnvironment;

    @Before
    public void setUp() throws Exception {
        mEpmsTestEnvironment = new EpmsTestEnvironment();
        mEpmsTestEnvironment.prepare();
        mEpmsTestEnvironment.startEpms();
    }

    @Test
    public void onUsbDisconnectedFwInformation() throws Exception {
        IAudioModeManagerService ammService = mEpmsTestEnvironment.getAudioModeManagerService();

        assertEquals(EFwVersionRequestResult.SUCCESS, mEpmsTestEnvironment.getFwVersion());

        mEpmsTestEnvironment.notifyUsbStatus(false);

        InOrder inOrder = inOrder(ammService);
        inOrder.verify(ammService, timeout(CALL_TIMEOUT))
                .unregisterOnEndPointStreamChangeListener(
                        any(AudioModeManager.OnEndPointStreamChangeListener.class));
        assertEquals(EFwVersionRequestResult.FAILURE, mEpmsTestEnvironment.getFwVersion());
    }

    @Test
    public void onUsbDisconnected() throws Exception {
        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        IEpmdCallback epmdCallback = mEpmsTestEnvironment.getEpmdCallback();
        ILinkEventListener mEnsListener = mEpmsTestEnvironment.getEnsListener();
        EndPointStatusHolder endPointStatusHolder = mEpmsTestEnvironment.getEndPointStatusHolder();
        IAudioModeManagerService ammService = mEpmsTestEnvironment.getAudioModeManagerService();
        IExtNetworkControllerBinder extNetworkControllerBinder =
                mEpmsTestEnvironment.getEnsControllerBinder();

        mEpmsTestEnvironment.notifyUsbStatus(false);

        InOrder inOrder =
                inOrder(
                        mEnsListener,
                        epmDaemonMock,
                        endPointStatusHolder,
                        ammService,
                        epmdCallback,
                        extNetworkControllerBinder);

        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopHealthCheck();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopDiagRead();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disconnect();
        inOrder.verify(endPointStatusHolder, timeout(CALL_TIMEOUT))
                .setEndPointStatus(EStartupResult.UNCONFIRMED);
        inOrder.verify(ammService, timeout(CALL_TIMEOUT))
                .unregisterOnEndPointStreamChangeListener(
                        any(AudioModeManager.OnEndPointStreamChangeListener.class));
        inOrder.verify(extNetworkControllerBinder, timeout(CALL_TIMEOUT))
                .setAvailable(any(), eq(false), eq(null));

        assertEquals(EFwVersionRequestResult.FAILURE, mEpmsTestEnvironment.getFwVersion());
    }
}

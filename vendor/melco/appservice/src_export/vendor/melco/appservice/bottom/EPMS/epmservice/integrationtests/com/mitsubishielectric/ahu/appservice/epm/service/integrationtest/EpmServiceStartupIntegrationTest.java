/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.integrationtest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.timeout;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmdCallback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.IAudioModeManagerService;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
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
    Entity.class,
    EndPointStatusHolder.class,
    LinkEventHandler.class,
    EpmdCallback.class
})
public class EpmServiceStartupIntegrationTest {
    static final int CALL_TIMEOUT = 100;
    private EpmsTestEnvironment mEpmsTestEnvironment;

    @Before
    public void setUp() throws Exception {
        mEpmsTestEnvironment = new EpmsTestEnvironment();
        mEpmsTestEnvironment.prepare();
    }

    @Test
    public void normalStartup() throws Exception {
        mEpmsTestEnvironment
                .startService()
                .waitForVpsListener()
                .notifyAppStart()
                .waitForStartComplete()
                .waitForEnsListener()
                .notifyUsbStatus(true) // Notify USB_CONNECTED from ENS to EPMS
                .waitForEpmdListener()
                .notifyCheckStartupResult((byte) 0, true)
                .waitForRequestVersion()
                .notifyOnVersionRequestResult(new FwVersion());

        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        IAudioModeManagerService audioModeManagerService =
                mEpmsTestEnvironment.getAudioModeManagerService();
        InOrder inOrder = inOrder(epmDaemonMock, audioModeManagerService);

        // Wait for startHealthCheck request to EpmDaemon
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).startHealthCheck();

        // Wait for startDiagRead request to EpmDaemon
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).startDiagRead();

        // Wait for registerOnEndPointStreamChangeListener
        inOrder.verify(audioModeManagerService, timeout(CALL_TIMEOUT))
                .registerOnEndPointStreamChangeListener(
                        any(AudioModeManager.OnEndPointStreamChangeListener.class));
    }
}

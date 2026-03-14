/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.integrationtest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.timeout;

import android.os.RemoteException;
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
    Entity.class,
    EndPointStatusHolder.class,
    LinkEventHandler.class,
    EpmdCallback.class,
})
public class SuspendIntegrationTest {
    private static final int CALL_TIMEOUT = 100;
    private EpmsTestEnvironment mEpmsTestEnvironment;

    @Before
    public void setUp() throws Exception {
        mEpmsTestEnvironment = new EpmsTestEnvironment();
        mEpmsTestEnvironment.prepare().startEpms();
    }

    @Test
    public void suspendFromNormalOperation() throws RemoteException {
        mEpmsTestEnvironment.notifyOnAppStop();

        IEpmDaemon epmDaemonMock = mEpmsTestEnvironment.getEpmDaemonMock();
        IAudioModeManagerService ammServiceMock = mEpmsTestEnvironment.getAudioModeManagerService();
        VehiclePowerServiceManager vpm = mEpmsTestEnvironment.getVpm();

        InOrder inOrder = inOrder(epmDaemonMock, ammServiceMock, vpm);
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopHealthCheck();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).stopDiagRead();
        inOrder.verify(ammServiceMock, timeout(CALL_TIMEOUT))
                .unregisterOnEndPointStreamChangeListener(
                        any(AudioModeManager.OnEndPointStreamChangeListener.class));
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disconnect();
        inOrder.verify(epmDaemonMock, timeout(CALL_TIMEOUT)).disableEndpoint();
        inOrder.verify(vpm).stopCompleteApp(anyString());
    }
}

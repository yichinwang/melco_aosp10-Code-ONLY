/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.integrationtest;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmdCallback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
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
    LinkEventHandler.class,
    EpmdCallback.class,
    Entity.class
})
public class StartStopAudioStreamIntegrationTest {
    private final int START_STREAM = 0;
    private final int STOP_STREAM = 1;
    private EpmsTestEnvironment mEpmsTestEnvironment;
    private AudioModeManager.OnEndPointStreamChangeListener mAmmListener;

    @Before
    public void setUp() throws Exception {
        mEpmsTestEnvironment = new EpmsTestEnvironment();
        mEpmsTestEnvironment.prepare().startEpms();
    }

    @Test
    public void startAudioStream() throws Exception {
        mAmmListener = mEpmsTestEnvironment.getAmmListener();
        mAmmListener.onEndPointStreamChangeAction(START_STREAM);
        verify(mEpmsTestEnvironment.getEpmDaemonMock(), timeout(100)).startAudioStream();
    }

    @Test
    public void stopAudioStream() throws Exception {
        mAmmListener = mEpmsTestEnvironment.getAmmListener();
        mAmmListener.onEndPointStreamChangeAction(STOP_STREAM);
        verify(mEpmsTestEnvironment.getEpmDaemonMock(), timeout(100)).stopAudioStream();
    }
}

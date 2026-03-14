/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
import com.mitsubishielectric.ahu.efw.ddcontrol.JudgmentDisableInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    VehiclePowerServiceManager.class,
})
public class VpsStartTaskTest {
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManager;
    @Mock private JudgmentDisableInterface mJudDisInterfaceMock;
    private VpsStartTask uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        uut = new VpsStartTask(mVehiclePowerServiceManager, mJudDisInterfaceMock);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentManager_nullArg1() {
        new VpsStartTask(null, mJudDisInterfaceMock);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentManager_nullArg2() {
        new VpsStartTask(mVehiclePowerServiceManager, null);
    }

    @Test
    public void run() throws Exception {
        uut.run();
        verify(mJudDisInterfaceMock, times(1)).toggleDisable(false);
        verify(mVehiclePowerServiceManager, times(1))
                .startComplete(DdControlService.class.getCanonicalName());
    }
}

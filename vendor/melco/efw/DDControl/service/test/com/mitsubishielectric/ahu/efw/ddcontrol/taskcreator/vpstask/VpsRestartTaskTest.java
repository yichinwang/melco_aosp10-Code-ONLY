/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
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
public class VpsRestartTaskTest {
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManager;
    private VpsRestartTask uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        uut = new VpsRestartTask(mVehiclePowerServiceManager);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentManager_nullArg() {
        new VpsRestartTask(null);
    }

    @Test
    public void run() throws Exception {

        uut.run();
        verify(mVehiclePowerServiceManager, times(1))
                .restartCompleteEfw(DdControlService.class.getCanonicalName());
    }
}

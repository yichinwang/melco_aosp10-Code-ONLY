package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({EqParameterResponse.class})
public class EqParameterResponseTest {
    @Test
    public void MRL_26818_UT_001_test_getSetEqData() {
        final int DATA_SIZE = 248;
        byte[] data = new byte[DATA_SIZE];
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = data;
        EqParameterResponse response = new EqParameterResponse(cpuCommand);
        assertEquals(data, response.getEqData());
    }
}

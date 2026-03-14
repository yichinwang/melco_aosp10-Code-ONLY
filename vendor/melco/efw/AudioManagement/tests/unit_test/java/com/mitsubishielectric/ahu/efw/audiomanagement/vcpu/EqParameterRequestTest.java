package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({EqParameterRequest.class})
public class EqParameterRequestTest {
    private final int DATA_SIZE = 248;
    @Test
    public void MRL_26818_UT_001_test_getSetEqData() {
        byte[] data = new byte[DATA_SIZE];
        EqParameterRequest request = new EqParameterRequest(data);
        assertEquals(data, request.getEqData());
    }
    @Test(expected = IllegalArgumentException.class)
    public void MRL_26818_UT_002_test_setEqDataNullIllegalArgumentException() {
        EqParameterRequest request = new EqParameterRequest(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_26818_UT_003_test_setEqDataDataSizeIllegalArgumentException() {
        byte[] data = new byte[DATA_SIZE - 1];
        EqParameterRequest request = new EqParameterRequest(data);
    }
}

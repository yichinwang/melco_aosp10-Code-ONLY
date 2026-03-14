/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;

public class VrBlowerSettingResponseTest {

    @Test
    public void MRL_72956_001_getSetStatus() {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[]{VrBlowerSettingResponse.STATUS_ACTIVE};
        VrBlowerSettingResponse response = new VrBlowerSettingResponse(cpuCommand);
        assertEquals(VrBlowerSettingResponse.STATUS_ACTIVE, response.getStatus());
        cpuCommand.data = new byte[]{VrBlowerSettingResponse.STATUS_NOT_ACTIVE};
        response = new VrBlowerSettingResponse(cpuCommand);
        assertEquals(VrBlowerSettingResponse.STATUS_NOT_ACTIVE, response.getStatus());
    }

    @Test
    public void MRL_72956_UT_002_setStatusIllegalArgumentException() {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[]{TestConstants.ILLEGAL_VALUE_1};
        VrBlowerSettingResponse response = new VrBlowerSettingResponse(cpuCommand);
        assertTrue(response.isInvalidCommand());
    }
}

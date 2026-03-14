/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AuxDetectionInfoStatus.class})
public class AuxDetectionInfoStatusTest {

    @Test
    public void MRL_1289_UT_001_test_getAuxDetectionInfo() {
        AuxDetectionInfoStatus auxDetectionInfoStatus = new AuxDetectionInfoStatus();
        auxDetectionInfoStatus.setAuxDetectionInfo(AuxDetectionInfoNotification.AUX_CONNECTED);
        assertEquals(auxDetectionInfoStatus.getAuxDetectionInfo(),
                AuxDetectionInfoNotification.AUX_CONNECTED);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setAuxDetectionInfo() {
        AuxDetectionInfoStatus auxDetectionInfoStatus = new AuxDetectionInfoStatus();
        auxDetectionInfoStatus.setAuxDetectionInfo(AuxDetectionInfoNotification.AUX_DISCONNECTED);
        assertEquals(auxDetectionInfoStatus.getAuxDetectionInfo(),
                AuxDetectionInfoNotification.AUX_DISCONNECTED);
        auxDetectionInfoStatus.setAuxDetectionInfo(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        AuxDetectionInfoStatus auxDetectionInfoStatus = new AuxDetectionInfoStatus();
        assertEquals(auxDetectionInfoStatus.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_STATUS);
    }

    @Test
    public void MRL_1289_UT_004_test_createAuxDetectionInfoStatus() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_STATUS;
        command.data = new byte[1];
        command.data[0] = AuxDetectionInfoStatus.AUX_CONNECTED;
        // Tries to create an object
        new AuxDetectionInfoStatus(command);
    }
}
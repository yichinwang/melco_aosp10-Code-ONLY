/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AuxDetectionInfoNotification.class})
public class AuxDetectionInfoNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getAuxDetectionInfo() {
        AuxDetectionInfoNotification auxDetectionInfoNotification =
                new AuxDetectionInfoNotification();
        auxDetectionInfoNotification.setAuxDetectionInfo(
                AuxDetectionInfoNotification.AUX_CONNECTED);
        assertEquals(auxDetectionInfoNotification.getAuxDetectionInfo(),
                AuxDetectionInfoNotification.AUX_CONNECTED);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setAuxDetectionInfo() {
        AuxDetectionInfoNotification auxDetectionInfoNotification =
                new AuxDetectionInfoNotification();
        auxDetectionInfoNotification.setAuxDetectionInfo(
                AuxDetectionInfoNotification.AUX_DISCONNECTED);
        assertEquals(auxDetectionInfoNotification.getAuxDetectionInfo(),
                AuxDetectionInfoNotification.AUX_DISCONNECTED);
        auxDetectionInfoNotification.setAuxDetectionInfo(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        AuxDetectionInfoNotification auxDetectionInfoNotification =
                new AuxDetectionInfoNotification();
        assertEquals(auxDetectionInfoNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_NOTIFICATION);
    }

    @Test
    public void MRL_1289_UT_004_test_createAuxDetectionInfoNotification() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_NOTIFICATION;
        command.data = new byte[1];
        command.data[0] = AuxDetectionInfoNotification.AUX_CONNECTED;
        new AuxDetectionInfoNotification(command);
        command.data[0] = TestConstants.ILLEGAL_VALUE_1;
        AuxDetectionInfoNotification notification = new AuxDetectionInfoNotification(command);
        Assert.assertTrue(notification.isInvalidCommand());
    }
}
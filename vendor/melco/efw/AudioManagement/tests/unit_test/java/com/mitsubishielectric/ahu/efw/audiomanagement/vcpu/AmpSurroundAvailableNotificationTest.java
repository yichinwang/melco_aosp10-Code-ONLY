/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class AmpSurroundAvailableNotificationTest {

    @Test
    public void MRL_44745_UT_001_getSetSurroundSoundAvailable() {
        CpuCommand command = new CpuCommand();
        command.data = new byte[] { AmpSurroundAvailableNotification.SURROUND_AVAILABLE_TRUE };
        AmpSurroundAvailableNotification notification = new AmpSurroundAvailableNotification(command);
        Assertions.assertEquals(AmpSurroundAvailableNotification.SURROUND_AVAILABLE_TRUE,
                notification.getSurroundAvailableState());
        command.data = new byte[] { AmpSurroundAvailableNotification.SURROUND_AVAILABLE_FALSE };
        notification = new AmpSurroundAvailableNotification(command);
        Assertions.assertEquals(AmpSurroundAvailableNotification.SURROUND_AVAILABLE_FALSE,
                notification.getSurroundAvailableState());
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_44745_UT_002_setSurroundSoundAvailableException() {
        CpuCommand command = new CpuCommand();
        command.data = new byte[] {TestConstants.ILLEGAL_VALUE_1};
        AmpSurroundAvailableNotification notification = new AmpSurroundAvailableNotification(command);
    }
}

/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MuteStateChangeNotification.class})
public class RingtoneMuteStateChangeNotificationTest {

    @Test
    public void MRL_2566_UT_001_test_getRingtoneMuteState() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION;
        command.data = new byte[1];
        command.data[0] = 0x01;
        RingtoneMuteStateChangeNotification ringtoneMuteStateChangeNotification =
                new RingtoneMuteStateChangeNotification(command);
        assertEquals(ringtoneMuteStateChangeNotification.getRingtoneMuteState(),
                RingtoneMuteStateChangeNotification.MUTE_STATE_ON);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2566_UT_002_test_setRingtoneMuteState() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION;
        command.data = new byte[1];
        command.data[0] = 0x01;
        RingtoneMuteStateChangeNotification ringtoneMuteStateChangeNotification =
                new RingtoneMuteStateChangeNotification(command);
        assertEquals(ringtoneMuteStateChangeNotification.getRingtoneMuteState(),
                RingtoneMuteStateChangeNotification.MUTE_STATE_ON);
        ringtoneMuteStateChangeNotification.setRingtoneMuteState(
                RingtoneMuteStateChangeNotification.MUTE_STATE_OFF);
        assertEquals(ringtoneMuteStateChangeNotification.getRingtoneMuteState(),
                RingtoneMuteStateChangeNotification.MUTE_STATE_OFF);
        ringtoneMuteStateChangeNotification.setRingtoneMuteState(0x02);
    }

    @Test
    public void MRL_2566_UT_003_test_getSubCmdValue() {
        RingtoneMuteStateChangeNotification ringtoneMuteStateChangeNotification =
                new RingtoneMuteStateChangeNotification();
        assertEquals(ringtoneMuteStateChangeNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION);
    }
}
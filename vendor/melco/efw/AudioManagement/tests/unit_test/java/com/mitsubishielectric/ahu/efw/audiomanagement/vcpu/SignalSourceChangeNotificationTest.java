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
@PrepareForTest({SignalSourceChangeNotification.class})
public class SignalSourceChangeNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getSignalSourceStatus() {
        SignalSourceChangeNotification signalSourceChangeNotification =
                new SignalSourceChangeNotification();
        signalSourceChangeNotification.setSignalSourceStatus(
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_DEACTIVE);
        assertEquals(signalSourceChangeNotification.getSignalSourceStatus(),
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_DEACTIVE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setSignalSourceStatus() {
        SignalSourceChangeNotification signalSourceChangeNotification =
                new SignalSourceChangeNotification();
        signalSourceChangeNotification.setSignalSourceStatus(
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_ACTIVE);
        assertEquals(signalSourceChangeNotification.getSignalSourceStatus(),
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_ACTIVE);
        signalSourceChangeNotification.setSignalSourceStatus(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        SignalSourceChangeNotification signalSourceChangeNotification =
                new SignalSourceChangeNotification();
        assertEquals(signalSourceChangeNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION);
    }

    @Test
    public void MRL_1289_UT_004_test_createSignalSourceChangeNotification() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION;
        command.data = new byte[1];
        command.data[0] = SignalSourceStateGettingResponse.SIGNAL_SOURCE_STATUS_ACTIVE;
        new SignalSourceChangeNotification(command);
    }
}
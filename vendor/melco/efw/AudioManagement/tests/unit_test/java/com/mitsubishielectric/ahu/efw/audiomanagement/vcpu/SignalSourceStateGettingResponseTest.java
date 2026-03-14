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
@PrepareForTest({SignalSourceStateGettingResponse.class})
public class SignalSourceStateGettingResponseTest {

    @Test
    public void MRL_1289_UT_001_test_getSignalSourceStatus() {
        SignalSourceStateGettingResponse signalSourceStateGettingResponse =
                new SignalSourceStateGettingResponse();
        signalSourceStateGettingResponse.setSignalSourceStatus(
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_DEACTIVE);
        assertEquals(signalSourceStateGettingResponse.getSignalSourceStatus(),
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_DEACTIVE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setSignalSourceStatus() {
        SignalSourceStateGettingResponse signalSourceStateGettingResponse =
                new SignalSourceStateGettingResponse();
        signalSourceStateGettingResponse.setSignalSourceStatus(
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_ACTIVE);
        assertEquals(signalSourceStateGettingResponse.getSignalSourceStatus(),
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_ACTIVE);
        signalSourceStateGettingResponse.setSignalSourceStatus(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        SignalSourceStateGettingResponse signalSourceStateGettingResponse =
                new SignalSourceStateGettingResponse();
        assertEquals(signalSourceStateGettingResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_RESPONSE);
    }

    @Test
    public void MRL_1289_UT_004_test_createSignalSourceStateGettingResponse() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_RESPONSE;
        command.data = new byte[1];
        command.data[0] = SignalSourceStateGettingResponse.SIGNAL_SOURCE_STATUS_ACTIVE;
        new SignalSourceStateGettingResponse(command);
}
}
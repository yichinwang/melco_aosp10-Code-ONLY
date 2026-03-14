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
@PrepareForTest({CanMuteStateGettingResponse.class})
public class CanMuteStateGettingResponseTest {

    @Test
    public void MRL_1289_UT_001_test_getFleetVehicleMute() {
        CanMuteStateGettingResponse canMuteStateGettingResponse = new CanMuteStateGettingResponse();
        canMuteStateGettingResponse.setFleetVehicleMute(CanMuteStateGettingResponse.MUTE_STATE_OFF);
        assertEquals(canMuteStateGettingResponse.getFleetVehicleMute(),
                CanMuteStateGettingResponse.MUTE_STATE_OFF);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setFleetVehicleMute() {
        CanMuteStateGettingResponse canMuteStateGettingResponse = new CanMuteStateGettingResponse();
        canMuteStateGettingResponse.setFleetVehicleMute(CanMuteStateGettingResponse.MUTE_STATE_ON);
        assertEquals(canMuteStateGettingResponse.getFleetVehicleMute(),
                CanMuteStateGettingResponse.MUTE_STATE_ON);
        canMuteStateGettingResponse.setFleetVehicleMute(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getKeySenseEntertainmentMute() {
        CanMuteStateGettingResponse canMuteStateGettingResponse = new CanMuteStateGettingResponse();
        canMuteStateGettingResponse.setKeySenseEntertainmentMute(
                CanMuteStateGettingResponse.MUTE_STATE_OFF);
        assertEquals(canMuteStateGettingResponse.getKeySenseEntertainmentMute(),
                CanMuteStateGettingResponse.MUTE_STATE_OFF);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_004_test_setKeySenseEntertainmentMute() {
        CanMuteStateGettingResponse canMuteStateGettingResponse = new CanMuteStateGettingResponse();
        canMuteStateGettingResponse.setKeySenseEntertainmentMute(
                CanMuteStateGettingResponse.MUTE_STATE_ON);
        assertEquals(canMuteStateGettingResponse.getKeySenseEntertainmentMute(),
                CanMuteStateGettingResponse.MUTE_STATE_ON);
        canMuteStateGettingResponse.setKeySenseEntertainmentMute(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        CanMuteStateGettingResponse canMuteStateGettingResponse = new CanMuteStateGettingResponse();
        assertEquals(canMuteStateGettingResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_CANMUTE_STATE_GETTING_RESPONSE);
    }

    @Test
    public void MRL_1289_UT_006_test_createCanMuteStateGettingResponse() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_STATE_GETTING_RESPONSE;
        command.data = new byte[] {
                CanMuteStateGettingResponse.MUTE_STATE_OFF,
                CanMuteStateGettingResponse.MUTE_STATE_ON
        };
        new CanMuteStateGettingResponse(command);
    }

    @Test
    public void MRL_56127_UT_001_test_createCanMuteStateGettingResponse_All() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_STATE_GETTING_RESPONSE;
        command.data = new byte[] {
                CanMuteStateGettingResponse.MUTE_STATE_OFF,
                CanMuteStateGettingResponse.MUTE_STATE_ON,
                CanMuteStateGettingResponse.MUTE_STATE_ON
        };
        new CanMuteStateGettingResponse(command);
    }

    @Test
    public void MRL_56127_UT_002_test_createCanMuteStateGettingResponse_Reverse() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_STATE_GETTING_RESPONSE;
        command.data = new byte[] {
                CanMuteStateGettingResponse.MUTE_STATE_OFF
        };
        new CanMuteStateGettingResponse(command);
    }

    @Test
    public void MRL_56127_UT_003_test_createCanMuteStateGettingResponse() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_STATE_GETTING_RESPONSE;
        command.data = new byte[] {
                CanMuteStateGettingResponse.MUTE_STATE_OFF,
                CanMuteStateGettingResponse.MUTE_STATE_OFF,
                CanMuteStateGettingResponse.MUTE_STATE_OFF,
                CanMuteStateGettingResponse.MUTE_STATE_OFF,
        };
        CanMuteStateGettingResponse response = new CanMuteStateGettingResponse(command);
        Assert.assertTrue(response.isInvalidCommand());
    }

    @Test
    public void MRL_56127_UT_004_test_setReverseMute() {
        CanMuteStateGettingResponse canMuteStateGettingResponse = new CanMuteStateGettingResponse();
        canMuteStateGettingResponse.setReverseMute(
                CanMuteStateGettingResponse.MUTE_STATE_OFF);
        assertEquals(canMuteStateGettingResponse.getReverseMute(),
                CanMuteStateGettingResponse.MUTE_STATE_OFF);
        canMuteStateGettingResponse.setReverseMute(
                CanMuteStateGettingResponse.MUTE_STATE_ON);
        assertEquals(canMuteStateGettingResponse.getReverseMute(),
                CanMuteStateGettingResponse.MUTE_STATE_ON);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_56127_UT_005_test_getReverseMute() {
        CanMuteStateGettingResponse canMuteStateGettingResponse = new CanMuteStateGettingResponse();
        canMuteStateGettingResponse.setReverseMute(5);
    }

}
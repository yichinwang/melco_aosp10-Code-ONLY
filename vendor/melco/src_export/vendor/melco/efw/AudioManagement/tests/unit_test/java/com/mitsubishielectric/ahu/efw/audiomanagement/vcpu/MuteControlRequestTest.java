/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MuteControlRequest.class})
public class MuteControlRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getMuteState() {
        MuteControlRequest muteControlRequest = new MuteControlRequest(
                MuteControlRequest.MUTE_STATE_ON);
        assertEquals(muteControlRequest.getMuteState(), MuteControlRequest.MUTE_STATE_ON);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setMuteState() {
        MuteControlRequest muteControlRequest = new MuteControlRequest(
                MuteControlRequest.MUTE_STATE_OFF);
        assertEquals(muteControlRequest.getMuteState(), MuteControlRequest.MUTE_STATE_OFF);
        muteControlRequest.setMuteState(0x05);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        MuteControlRequest muteControlRequest = new MuteControlRequest(
                MuteControlRequest.MUTE_STATE_TOGGLE);
        assertEquals(muteControlRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MUTE_CONTROL_REQUEST);
    }
}
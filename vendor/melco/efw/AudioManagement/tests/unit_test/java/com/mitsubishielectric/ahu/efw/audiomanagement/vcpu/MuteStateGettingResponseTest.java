/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MuteStateGettingResponse.class})
public class MuteStateGettingResponseTest {

    @Test
    public void MRL_1289_UT_001_test_getMuteStateGettingStatus() {
        MuteStateGettingResponse muteStateGettingResponse = new MuteStateGettingResponse();
        muteStateGettingResponse.setMuteStateGettingStatus(MuteStateGettingResponse.MUTE_STATE_ON);
        assertEquals(muteStateGettingResponse.getMuteStateGettingStatus(),
                MuteStateGettingResponse.MUTE_STATE_ON);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setMuteStateGettingStatus() {
        MuteStateGettingResponse muteStateGettingResponse = new MuteStateGettingResponse();
        muteStateGettingResponse.setMuteStateGettingStatus(MuteStateGettingResponse.MUTE_STATE_OFF);
        assertEquals(muteStateGettingResponse.getMuteStateGettingStatus(),
                MuteStateGettingResponse.MUTE_STATE_OFF);
        muteStateGettingResponse.setMuteStateGettingStatus(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        MuteStateGettingResponse muteStateGettingResponse = new MuteStateGettingResponse();
        assertEquals(muteStateGettingResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE);
    }
}
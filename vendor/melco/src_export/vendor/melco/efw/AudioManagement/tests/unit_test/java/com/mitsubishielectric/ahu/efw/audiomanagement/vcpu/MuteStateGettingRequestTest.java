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
@PrepareForTest({MuteStateGettingRequest.class})
public class MuteStateGettingRequestTest {

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        MuteStateGettingRequest muteStateGettingRequest = new MuteStateGettingRequest();
        assertEquals(muteStateGettingRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_REQUEST);
    }
}
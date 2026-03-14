/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioSettingGettingRequest.class})
public class AudioSettingGettingRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getSubCmdValue() {
        AudioSettingGettingRequest audioSettingGettingRequest = new AudioSettingGettingRequest();
        assertEquals(audioSettingGettingRequest.subCmd,
                VCpuCommands.SUBCMD_AUDIO_SETTING_GETTING_REQUEST);
    }
}
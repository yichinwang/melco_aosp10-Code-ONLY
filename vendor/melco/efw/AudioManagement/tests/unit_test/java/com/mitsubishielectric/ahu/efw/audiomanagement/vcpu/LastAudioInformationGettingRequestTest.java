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
@PrepareForTest({LastAudioInformationGettingRequest.class})
public class LastAudioInformationGettingRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getSubCmdValue() {
        LastAudioInformationGettingRequest lastAudioInformationGettingRequest =
                new LastAudioInformationGettingRequest();
        assertEquals(lastAudioInformationGettingRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_GETTING_REQUEST);
    }
}
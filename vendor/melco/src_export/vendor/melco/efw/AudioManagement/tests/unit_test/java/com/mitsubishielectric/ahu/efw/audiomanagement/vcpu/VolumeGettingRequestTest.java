/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VolumeGettingRequest.class})
public class VolumeGettingRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getSubCmdValue() {
        VolumeGettingRequest volumeGettingRequest = new VolumeGettingRequest();
        assertEquals(volumeGettingRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_REQUEST);
        assertFalse(volumeGettingRequest.getSubCmdValue()
                == VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE);
    }
}
/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class AmpSurroundAvailableGettingRequestTest {

    @Test
    public void MRL_44745_UT_001_request() {
        AmpSurroundAvailableGettingRequest request = new AmpSurroundAvailableGettingRequest();
        Assertions.assertEquals(VCpuCommands.SUBCMD_AUDIO_AMP_SURROUND_AVAILABLE_GETTING_REQUEST,
                request.getSubCmdValue());
    }
}

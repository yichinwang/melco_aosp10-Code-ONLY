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
@PrepareForTest({AudioModeStateGettingRequest.class})
public class AudioModeStateGettingRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        AudioModeStateGettingRequest audioModeStateGettingRequest =
                new AudioModeStateGettingRequest(0x06);
        assertEquals(audioModeStateGettingRequest.getSequenceNumber(), 0x06);
        assertFalse(audioModeStateGettingRequest.getSequenceNumber() == 0x07);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        AudioModeStateGettingRequest audioModeStateGettingRequest =
                new AudioModeStateGettingRequest(0x05);
        audioModeStateGettingRequest.setSequenceNumber(0x07);
        assertEquals(audioModeStateGettingRequest.getSequenceNumber(), 0x07);
        assertFalse(audioModeStateGettingRequest.getSequenceNumber() == 0x05);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        AudioModeStateGettingRequest audioModeStateGettingRequest =
                new AudioModeStateGettingRequest(0x05);
        assertEquals(audioModeStateGettingRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MODE_STATE_GETTING_REQUEST);
        assertFalse(audioModeStateGettingRequest.getSubCmdValue()
                == VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException {
        AudioModeStateGettingRequest audioModeStateGettingRequest =
                new AudioModeStateGettingRequest(0x06);
        audioModeStateGettingRequest.setSequenceNumber(AbstractCommand.SEQUENCE_NUMBER_BOTTOM_RANGE - 1);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException {
        AudioModeStateGettingRequest audioModeStateGettingRequest =
                new AudioModeStateGettingRequest(0x06);
        audioModeStateGettingRequest.setSequenceNumber(AbstractCommand.SEQUENCE_NUMBER_TOP_RANGE + 1);
    }
}
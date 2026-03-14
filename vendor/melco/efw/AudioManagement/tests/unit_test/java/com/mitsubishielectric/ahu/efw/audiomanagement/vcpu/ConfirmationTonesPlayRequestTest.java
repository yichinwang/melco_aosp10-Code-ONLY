/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand
        .SEQUENCE_NUMBER_BOTTOM_RANGE;
import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand
        .SEQUENCE_NUMBER_TOP_RANGE;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ConfirmationTonesPlayRequest.class})
public class ConfirmationTonesPlayRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        ConfirmationTonesPlayRequest confirmationTonesPlayRequest =
                new ConfirmationTonesPlayRequest(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        assertEquals(confirmationTonesPlayRequest.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        ConfirmationTonesPlayRequest confirmationTonesPlayRequest =
                new ConfirmationTonesPlayRequest(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        confirmationTonesPlayRequest.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_2);
        assertEquals(confirmationTonesPlayRequest.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_2);
    }

    @Test
    public void MRL_1289_UT_003_test_getConfirmationTonesType() {
        ConfirmationTonesPlayRequest confirmationTonesPlayRequest =
                new ConfirmationTonesPlayRequest(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF2);
        assertEquals(confirmationTonesPlayRequest.getConfirmationTonesType(),
                ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_004_test_setConfirmationTonesType() {
        ConfirmationTonesPlayRequest confirmationTonesPlayRequest =
                new ConfirmationTonesPlayRequest(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        confirmationTonesPlayRequest.setConfirmationTonesType(
                ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF2);
        assertEquals(confirmationTonesPlayRequest.getConfirmationTonesType(),
                ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF2);
        confirmationTonesPlayRequest.setConfirmationTonesType(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        ConfirmationTonesPlayRequest confirmationTonesPlayRequest =
                new ConfirmationTonesPlayRequest(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        assertEquals(confirmationTonesPlayRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_REQUEST);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException {
        ConfirmationTonesPlayRequest confirmationTonesPlayRequest =
                new ConfirmationTonesPlayRequest(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        confirmationTonesPlayRequest.setSequenceNumber(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException {
        ConfirmationTonesPlayRequest confirmationTonesPlayRequest =
                new ConfirmationTonesPlayRequest(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        confirmationTonesPlayRequest.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_004_test_setConfirmationTonesTypeUpperBound() {
        ConfirmationTonesPlayRequest confirmationTonesPlayRequest =
                new ConfirmationTonesPlayRequest(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        confirmationTonesPlayRequest.setConfirmationTonesType(
                ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF5 + 1);
    }
}
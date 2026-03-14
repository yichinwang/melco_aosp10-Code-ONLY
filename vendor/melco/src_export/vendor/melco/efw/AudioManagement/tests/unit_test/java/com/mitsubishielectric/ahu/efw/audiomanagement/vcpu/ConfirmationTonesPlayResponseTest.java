/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ConfirmationTonesPlayResponse.class})
public class ConfirmationTonesPlayResponseTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(confirmationTonesPlayResponse.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setSequenceNumber(AbstractCommand
                .SEQUENCE_NUMBER_BOTTOM_RANGE);
        assertEquals(confirmationTonesPlayResponse.getSequenceNumber(),
                AbstractCommand.SEQUENCE_NUMBER_BOTTOM_RANGE);
        confirmationTonesPlayResponse.setSequenceNumber(AbstractCommand
                .SEQUENCE_NUMBER_TOP_RANGE);
        assertEquals(confirmationTonesPlayResponse.getSequenceNumber(),
                AbstractCommand.SEQUENCE_NUMBER_TOP_RANGE);
    }

    @Test
    public void MRL_1289_UT_003_test_getConfirmationTonesType() {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setConfirmationTonesType(
                ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF2);
        assertEquals(confirmationTonesPlayResponse.getConfirmationTonesType(),
                ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_004_test_setConfirmationTonesType() {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setConfirmationTonesType(
                ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        assertEquals(confirmationTonesPlayResponse.getConfirmationTonesType(),
                ConfirmationTonesPlayRequest.CONFIRMATION_PLAY_TONES_TYPE_CONF3);
        confirmationTonesPlayResponse.setConfirmationTonesType(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_005_test_getResult() {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setResult(
                EntertainmentAndInformationAlertsPlayResponse.RESULT_NG);
        assertEquals(confirmationTonesPlayResponse.getResult(),
                EntertainmentAndInformationAlertsPlayResponse.RESULT_NG);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_006_test_setResult() {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setResult(
                EntertainmentAndInformationAlertsPlayResponse.RESULT_OK);
        assertEquals(confirmationTonesPlayResponse.getResult(),
                EntertainmentAndInformationAlertsPlayResponse.RESULT_OK);
        confirmationTonesPlayResponse.setResult(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_007_test_getSubCmdValue() {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        assertEquals(confirmationTonesPlayResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE);
    }

    @Test
    public void MRL_1289_UT_008_test_createConfirmationTonesPlayResponse() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE;
        command.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF1,
                ConfirmationTonesPlayResponse.RESULT_OK
        };
        new ConfirmationTonesPlayResponse(command);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setSequenceNumber(AbstractCommand
                .SEQUENCE_NUMBER_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setSequenceNumber(AbstractCommand
                .SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_34216_UT_002_test_setConfirmationTonesTypeExceptionUpperBound()
            throws IllegalArgumentException {
        ConfirmationTonesPlayResponse confirmationTonesPlayResponse =
                new ConfirmationTonesPlayResponse();
        confirmationTonesPlayResponse.setConfirmationTonesType(
                ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF5 + 1);
    }
}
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
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({EntertainmentAndInformationAlertsPlayResponse.class})
public class EntertainmentAndInformationAlertsPlayResponseTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse.setSequenceNumber(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse.setSequenceNumber(SEQUENCE_NUMBER_BOTTOM_RANGE);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getSequenceNumber(),
                SEQUENCE_NUMBER_BOTTOM_RANGE);
        entertainmentAndInformationAlertsPlayResponse.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getSequenceNumber(),
                SEQUENCE_NUMBER_TOP_RANGE);
    }

    @Test
    public void MRL_1289_UT_003_test_getAlertType() {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT3);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT3);
    }

    @Test
    public void MRL_1289_UT_004_test_setAlertType() {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1);
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT2);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT2);
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT3);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT3);
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT4);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT4);
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT5);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT5);
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT6);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT6);
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT7);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT7);
        entertainmentAndInformationAlertsPlayResponse.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT8);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT8);
    }

    @Test
    public void MRL_1289_UT_005_test_getResult() {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse.setResult(
                EntertainmentAndInformationAlertsPlayResponse.RESULT_NG);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getResult(),
                EntertainmentAndInformationAlertsPlayResponse.RESULT_NG);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_006_test_setResult() {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse.setResult(
                EntertainmentAndInformationAlertsPlayResponse.RESULT_OK);
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getResult(),
                EntertainmentAndInformationAlertsPlayResponse.RESULT_OK);
        entertainmentAndInformationAlertsPlayResponse.setResult(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_007_test_getSubCmdValue() {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        assertEquals(entertainmentAndInformationAlertsPlayResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE);
    }

    @Test
    public void MRL_1289_UT_008_test_createEntertainmentAndInformationAlertsPlayResponse() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd =
                VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE;
        command.data = new byte[] {
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT1,
                EntertainmentAndInformationAlertsPlayResponse.RESULT_OK
        };
        new EntertainmentAndInformationAlertsPlayResponse(command);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse
                .setSequenceNumber(SEQUENCE_NUMBER_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse
                .setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setAlertTypeExceptionLowerBound()
            throws IllegalArgumentException {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse
                .setAlertType(EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1 - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setAlertTypeExceptionUpperBound()
            throws IllegalArgumentException {
        EntertainmentAndInformationAlertsPlayResponse
                entertainmentAndInformationAlertsPlayResponse =
                new EntertainmentAndInformationAlertsPlayResponse();
        entertainmentAndInformationAlertsPlayResponse
                .setAlertType(EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT9 + 1);
    }
}
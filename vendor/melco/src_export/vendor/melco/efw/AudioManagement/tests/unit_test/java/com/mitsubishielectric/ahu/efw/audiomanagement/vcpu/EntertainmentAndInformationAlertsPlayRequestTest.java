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

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({EntertainmentAndInformationAlertsPlayRequest.class})
public class EntertainmentAndInformationAlertsPlayRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(0x01,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getSequenceNumber(), 0x01);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(SEQUENCE_NUMBER_BOTTOM_RANGE,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT2);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getSequenceNumber(),
                SEQUENCE_NUMBER_BOTTOM_RANGE);
        entertainmentAndInformationAlertsPlayRequest.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getSequenceNumber(),
                SEQUENCE_NUMBER_TOP_RANGE);
    }

    @Test
    public void MRL_1289_UT_003_test_getAlertType() {
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(0x01,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT3);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT3);

    }

    @Test
    public void MRL_1289_UT_004_test_setAlertType() {
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(
                        SEQUENCE_NUMBER_BOTTOM_RANGE + 1,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT2);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT2);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT3);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT3);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT4);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT4);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT5);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT5);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT6);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT6);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT7);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT7);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT8);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getAlertType(),
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT8);
    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(0x01,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT5);
        assertEquals(entertainmentAndInformationAlertsPlayRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_REQUEST);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException{
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(SEQUENCE_NUMBER_BOTTOM_RANGE,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT2);
        entertainmentAndInformationAlertsPlayRequest.setSequenceNumber(
                SEQUENCE_NUMBER_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException{
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(SEQUENCE_NUMBER_BOTTOM_RANGE,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT2);
        entertainmentAndInformationAlertsPlayRequest.setSequenceNumber(
                SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setAlertTypeExceptionLowerBound()
            throws IllegalArgumentException {
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(SEQUENCE_NUMBER_BOTTOM_RANGE,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1 - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setAlertTypeExceptionUpperBound()
            throws IllegalArgumentException {
        EntertainmentAndInformationAlertsPlayRequest entertainmentAndInformationAlertsPlayRequest =
                new EntertainmentAndInformationAlertsPlayRequest(SEQUENCE_NUMBER_BOTTOM_RANGE,
                        EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT1);
        entertainmentAndInformationAlertsPlayRequest.setAlertType(
                EntertainmentAndInformationAlertsPlayRequest.ALERT_TYPE_ALERT9 + 1);
    }
}
/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(PowerMockRunner.class)
@PrepareForTest({InformationInterruptResponse.class})
public class InformationInterruptResponseTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(informationInterruptResponse.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(informationInterruptResponse.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        informationInterruptResponse.setSequenceNumber(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getDriverFrontMute() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setDriverFrontMute(InformationInterruptResponse.MUTE);
        assertEquals(informationInterruptResponse.getDriverFrontMute(),
                InformationInterruptResponse.MUTE);
        informationInterruptResponse.setDriverFrontMute(InformationInterruptResponse.UNMUTE);
        assertEquals(informationInterruptResponse.getDriverFrontMute(),
                InformationInterruptResponse.UNMUTE);
        informationInterruptResponse.setDriverFrontMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptResponse.getDriverFrontMute(),
                InformationInterruptResponse.ATTENUATE);
        informationInterruptResponse.setDriverFrontMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptResponse.getDriverFrontMute(),
                InformationInterruptResponse.NO_CHANGE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_004_test_setDriverFrontMute() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setDriverFrontMute(InformationInterruptResponse.UNMUTE);
        assertEquals(informationInterruptResponse.getDriverFrontMute(),
                InformationInterruptResponse.UNMUTE);
        informationInterruptResponse.setDriverFrontMute(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_005_test_getPassengerFrontMute() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setPassengerFrontMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptResponse.getPassengerFrontMute(),
                InformationInterruptResponse.ATTENUATE);
    }

    @Test
    public void MRL_1289_UT_006_test_setPassengerFrontMute() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setPassengerFrontMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptResponse.getPassengerFrontMute(),
                InformationInterruptResponse.ATTENUATE);
        informationInterruptResponse.setPassengerFrontMute(InformationInterruptResponse.MUTE);
        assertEquals(informationInterruptResponse.getPassengerFrontMute(),
                InformationInterruptResponse.MUTE);
        informationInterruptResponse.setPassengerFrontMute(InformationInterruptResponse.UNMUTE);
        assertEquals(informationInterruptResponse.getPassengerFrontMute(),
                InformationInterruptResponse.UNMUTE);
        informationInterruptResponse.setPassengerFrontMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptResponse.getPassengerFrontMute(),
                InformationInterruptResponse.NO_CHANGE);
    }

    @Test
    public void MRL_1289_UT_007_test_getDriverRearMute() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setDriverRearMute(InformationInterruptResponse.MUTE);
        assertEquals(informationInterruptResponse.getDriverRearMute(),
                InformationInterruptResponse.MUTE);
    }

    @Test
    public void MRL_1289_UT_008_test_setDriverRearMute() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setDriverRearMute(InformationInterruptResponse.MUTE);
        assertEquals(informationInterruptResponse.getDriverRearMute(),
                InformationInterruptResponse.MUTE);
        informationInterruptResponse.setDriverRearMute(InformationInterruptResponse.UNMUTE);
        assertEquals(informationInterruptResponse.getDriverRearMute(),
                InformationInterruptResponse.UNMUTE);
        informationInterruptResponse.setDriverRearMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptResponse.getDriverRearMute(),
                InformationInterruptResponse.ATTENUATE);
        informationInterruptResponse.setDriverRearMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptResponse.getDriverRearMute(),
                InformationInterruptResponse.NO_CHANGE);

    }

    @Test
    public void MRL_1289_UT_009_test_getPassengerRearMute() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setPassengerRearMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptResponse.getPassengerRearMute(),
                InformationInterruptResponse.ATTENUATE);
    }

    @Test
    public void MRL_1289_UT_010_test_setPassengerRearMute() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setPassengerRearMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptResponse.getPassengerRearMute(),
                InformationInterruptResponse.ATTENUATE);
        informationInterruptResponse.setPassengerRearMute(InformationInterruptResponse.MUTE);
        assertEquals(informationInterruptResponse.getPassengerRearMute(),
                InformationInterruptResponse.MUTE);
        informationInterruptResponse.setPassengerRearMute(InformationInterruptResponse.UNMUTE);
        assertEquals(informationInterruptResponse.getPassengerRearMute(),
                InformationInterruptResponse.UNMUTE);
        informationInterruptResponse.setPassengerRearMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptResponse.getPassengerRearMute(),
                InformationInterruptResponse.NO_CHANGE);
    }

    @Test
    public void MRL_1289_UT_011_test_getNaviControl() {
        int[] speakerOutputInterrupt = new int[]{
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT
        };
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        informationInterruptResponse.setNaviControl(
                new InfoControl(speakerOutputInterrupt,
                        InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1,
                        InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                        InfoControl.VOLUME_GROUP_NAVIGATION));
        assertEquals(informationInterruptResponse.getNaviControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1);
        assertEquals(informationInterruptResponse.getNaviControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptResponse.getNaviControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_012_test_setNaviControl() {
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        InfoControl naviInfoControl = new InfoControl();
        naviInfoControl.setDriverFrontInterrupt(TestConstants.ILLEGAL_VALUE_1);
        naviInfoControl.setPassengerFrontInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        naviInfoControl.setDriverRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        naviInfoControl.setPassengerRearInterrupt(TestConstants.ILLEGAL_VALUE_1);
        naviInfoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        naviInfoControl.setPriorityType(InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        naviInfoControl.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO);
        informationInterruptResponse.setNaviControl(naviInfoControl);
        assertEquals(informationInterruptResponse.getNaviControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1);
        assertEquals(informationInterruptResponse.getNaviControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptResponse.getNaviControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        naviInfoControl = null;
        informationInterruptResponse.setNaviControl(naviInfoControl);
    }

    @Test
    public void MRL_1289_UT_013_test_getTelControl() {
        int[] speakerOutputInterrupt = new int[]{
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT
        };
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        informationInterruptResponse.setTelControl(
                new InfoControl(speakerOutputInterrupt,
                        InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                        InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                        InfoControl.VOLUME_GROUP_NAVIGATION));
        assertEquals(informationInterruptResponse.getTelControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptResponse.getTelControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptResponse.getTelControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_014_test_setTelControl() {
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        InfoControl telInfoControl = new InfoControl();
        telInfoControl.setDriverFrontInterrupt(TestConstants.ILLEGAL_VALUE_1);
        telInfoControl.setPassengerFrontInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        telInfoControl.setDriverRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        telInfoControl.setPassengerRearInterrupt(TestConstants.ILLEGAL_VALUE_1);
        telInfoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        telInfoControl.setPriorityType(InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        telInfoControl.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        informationInterruptResponse.setTelControl(telInfoControl);
        assertEquals(informationInterruptResponse.getTelControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptResponse.getTelControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptResponse.getTelControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        telInfoControl = null;
        informationInterruptResponse.setTelControl(telInfoControl);

    }

    @Test
    public void MRL_1289_UT_015_test_getAlternateControl() {
        int[] speakerOutputInterrupt = new int[]{
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_NO_CHANGE,
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT
        };
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        informationInterruptResponse.setAlternateControl(
                new InfoControl(speakerOutputInterrupt,
                        InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT,
                        InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                        InfoControl.VOLUME_GROUP_NAVIGATION));
        assertEquals(informationInterruptResponse.getAlternateControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(
                informationInterruptResponse.getAlternateControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_NO_CHANGE);
        assertEquals(informationInterruptResponse.getAlternateControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptResponse.getAlternateControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_016_test_setAlternateControl() {
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        InfoControl alternateInfoControl = new InfoControl();
        alternateInfoControl.setDriverFrontInterrupt(TestConstants.ILLEGAL_VALUE_1);
        alternateInfoControl.setPassengerFrontInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        alternateInfoControl.setDriverRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        alternateInfoControl.setPassengerRearInterrupt(TestConstants.ILLEGAL_VALUE_1);
        alternateInfoControl.setCanAmpOut(TestConstants.ILLEGAL_VALUE_1);
        alternateInfoControl.setPriorityType(InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        alternateInfoControl.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        informationInterruptResponse.setAlternateControl(alternateInfoControl);
        assertEquals(informationInterruptResponse.getAlternateControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(
                informationInterruptResponse.getAlternateControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptResponse.getAlternateControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptResponse.getAlternateControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        alternateInfoControl = null;
        informationInterruptResponse.setAlternateControl(alternateInfoControl);
    }

    @Test
    public void MRL_1289_UT_017_test_getSubCmdValue() {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        assertEquals(informationInterruptResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE);
    }

    @Test
    public void MRL_1289_UT_018_test_createInformationInterruptResponse() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE;
        command.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                0b01010101,

                0b01010101,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1,
                InfoControl.PRIORITY_TYPE_NAV,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                InfoControl.VOLUME_GROUP_NAVIGATION,

                0b00,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_HFP_CALL_RCALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                InfoControl.VOLUME_GROUP_TEL,

                0b00,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_NAV,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
                InfoControl.VOLUME_GROUP_NAVIGATION,
        };

        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse(command);

        assertEquals(informationInterruptResponse.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(informationInterruptResponse.getDriverFrontMute(), 0b01);
        assertEquals(informationInterruptResponse.getPassengerFrontMute(), 0b01);
        assertEquals(informationInterruptResponse.getDriverRearMute(), 0b01);
        assertEquals(informationInterruptResponse.getPassengerRearMute(), 0b01);

        assertEquals(informationInterruptResponse.getNaviControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptResponse.getNaviControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1);
        assertEquals(informationInterruptResponse.getNaviControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_NAV);
        assertEquals(informationInterruptResponse.getNaviControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT);
        assertEquals(informationInterruptResponse.getNaviControl().getVolumeGroup(),
                InfoControl.VOLUME_GROUP_NAVIGATION);

        assertEquals(informationInterruptResponse.getTelControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getTelControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptResponse.getTelControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_HFP_CALL_RCALL);
        assertEquals(informationInterruptResponse.getTelControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL);
        assertEquals(informationInterruptResponse.getTelControl().getVolumeGroup(),
                InfoControl.VOLUME_GROUP_TEL);

        assertEquals(informationInterruptResponse.getAlternateControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(
                informationInterruptResponse.getAlternateControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptResponse.getAlternateControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptResponse.getAlternateControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_NAV);
        assertEquals(informationInterruptResponse.getAlternateControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK);
        assertEquals(informationInterruptResponse.getAlternateControl().getVolumeGroup(),
                InfoControl.VOLUME_GROUP_NAVIGATION);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setNaviControlException() {
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        InfoControl naviInfoControl = null;
        informationInterruptResponse.setNaviControl(naviInfoControl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setTelControlException() {
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        InfoControl naviInfoControl = null;
        informationInterruptResponse.setTelControl(naviInfoControl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setAlternateControlException() {
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        InfoControl naviInfoControl = null;
        informationInterruptResponse.setAlternateControl(naviInfoControl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setSequenceNumber() {
        InformationInterruptResponse informationInterruptResponse = new
            InformationInterruptResponse();
        informationInterruptResponse.setSequenceNumber(-0xff);
    }

    @Test
    public void MRL_2547_UT_005_test_setDriverFrontMute() {
        int[] speakerOutputInterrupt = new int[]{
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT
        };
        InformationInterruptResponse informationInterruptResponse = new
                InformationInterruptResponse();
        informationInterruptResponse.setNaviControl(
                new InfoControl(speakerOutputInterrupt,
                        InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1,
                        InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                        InfoControl.VOLUME_GROUP_NAVIGATION));

        speakerOutputInterrupt = new int[]{
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT
        };

        informationInterruptResponse.setTelControl(
                new InfoControl(speakerOutputInterrupt,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                InfoControl.VOLUME_GROUP_NAVIGATION));

        informationInterruptResponse.setAlternateControl(
                new InfoControl(speakerOutputInterrupt,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                InfoControl.VOLUME_GROUP_NAVIGATION));
        String str = informationInterruptResponse.toString();
        assertNotNull(str);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_006_test_setPassengerFrontMuteExceptionLowerBound()
            throws IllegalArgumentException {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setPassengerFrontMute(
                InformationInterruptResponse.UNMUTE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_007_test_setPassengerFrontMuteExceptionUpperBound()
            throws IllegalArgumentException {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setPassengerFrontMute(
                InformationInterruptResponse.NO_CHANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_008_test_setDriverRearMuteExceptionLowerBound()
            throws IllegalArgumentException {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setDriverRearMute(
                InformationInterruptResponse.UNMUTE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_009_test_setDriverRearMuteExceptionUpperBound()
            throws IllegalArgumentException {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setDriverRearMute(
                InformationInterruptResponse.NO_CHANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_008_test_setPassengerRearMuteExceptionLowerBound()
            throws IllegalArgumentException {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setPassengerRearMute(
                InformationInterruptResponse.UNMUTE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_009_test_setPassengerRearMuteExceptionUpperBound()
            throws IllegalArgumentException {
        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setPassengerRearMute(
                InformationInterruptResponse.NO_CHANGE + 1);
    }

}

/**setPassengerRearMute*/
/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({InformationInterruptRequest.class})
public class InformationInterruptRequestTest {
    public static final String TAG = InformationInterruptRequest.class.getSimpleName();

    private InfoControl naviInfoControl = null;
    private InfoControl telInfoControl = null;
    private InfoControl alternateInfoControl = null;
    private InformationInterruptRequest informationInterruptRequest = null;
    private int[] speakerOutputMute = new int[]{
            InformationInterruptRequest.MUTE,
            InformationInterruptRequest.MUTE,
            InformationInterruptRequest.MUTE,
            InformationInterruptRequest.MUTE,
    };

    @Before
    public void init() {
        naviInfoControl = new InfoControl(0b01010001,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1,
                InfoControl.PRIORITY_TYPE_NAV,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                InfoControl.VOLUME_GROUP_NAVIGATION);

        telInfoControl = new InfoControl(0b00, InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_HFP_CALL_RCALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                InfoControl.VOLUME_GROUP_TEL);

        alternateInfoControl = new InfoControl(0b00,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_NAV,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
                InfoControl.VOLUME_GROUP_NAVIGATION);
    }

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_2);
        assertEquals(informationInterruptRequest.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_2);

    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setSequenceNumber(AbstractCommand.SEQUENCE_NUMBER_TOP_RANGE);
        assertEquals(informationInterruptRequest.getSequenceNumber(),
                AbstractCommand.SEQUENCE_NUMBER_TOP_RANGE);
        informationInterruptRequest.setSequenceNumber(AbstractCommand.SEQUENCE_NUMBER_BOTTOM_RANGE);
        assertEquals(informationInterruptRequest.getSequenceNumber(),
                AbstractCommand.SEQUENCE_NUMBER_BOTTOM_RANGE);
    }

    @Test
    public void MRL_1289_UT_003_test_getDriverFrontMute() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setDriverFrontMute(InformationInterruptResponse.MUTE);
        assertEquals(informationInterruptRequest.getDriverFrontMute(),
                InformationInterruptResponse.MUTE);
    }

    @Test
    public void MRL_1289_UT_004_test_setDriverFrontMute() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setDriverFrontMute(InformationInterruptResponse.UNMUTE);
        assertEquals(informationInterruptRequest.getDriverFrontMute(),
                InformationInterruptResponse.UNMUTE);
        informationInterruptRequest.setDriverFrontMute(InformationInterruptResponse.MUTE);
        assertEquals(informationInterruptRequest.getDriverFrontMute(),
                InformationInterruptResponse.MUTE);
        informationInterruptRequest.setDriverFrontMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptRequest.getDriverFrontMute(),
                InformationInterruptResponse.ATTENUATE);
        informationInterruptRequest.setDriverFrontMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptRequest.getDriverFrontMute(),
                InformationInterruptResponse.NO_CHANGE);
    }

    @Test
    public void MRL_1289_UT_005_test_getPassengerFrontMute() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setPassengerFrontMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptRequest.getPassengerFrontMute(),
                InformationInterruptResponse.ATTENUATE);
    }

    @Test
    public void MRL_1289_UT_006_test_setPassengerFrontMute() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        assertEquals(informationInterruptRequest.getPassengerFrontMute(),
                InformationInterruptResponse.MUTE);
        informationInterruptRequest.setPassengerFrontMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptRequest.getPassengerFrontMute(),
                InformationInterruptResponse.ATTENUATE);
        informationInterruptRequest.setPassengerFrontMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptRequest.getPassengerFrontMute(),
                InformationInterruptResponse.NO_CHANGE);

    }

    @Test
    public void MRL_1289_UT_007_test_getDriverRearMute() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setDriverRearMute(InformationInterruptResponse.MUTE);
        assertEquals(informationInterruptRequest.getDriverRearMute(),
                InformationInterruptResponse.MUTE);
    }

    @Test
    public void MRL_1289_UT_008_test_setDriverRearMute() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        assertEquals(informationInterruptRequest.getDriverRearMute(),
                InformationInterruptResponse.MUTE);
        informationInterruptRequest.setDriverRearMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptRequest.getDriverRearMute(),
                InformationInterruptResponse.NO_CHANGE);
        informationInterruptRequest.setDriverRearMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptRequest.getDriverRearMute(),
                InformationInterruptResponse.ATTENUATE);
        informationInterruptRequest.setDriverRearMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptRequest.getDriverRearMute(),
                InformationInterruptResponse.NO_CHANGE);
    }

    @Test
    public void MRL_1289_UT_009_test_getPassengerRearMute() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setPassengerRearMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptRequest.getPassengerRearMute(),
                InformationInterruptResponse.ATTENUATE);
    }

    @Test
    public void MRL_1289_UT_010_test_setPassengerRearMute() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        assertEquals(informationInterruptRequest.getPassengerRearMute(),
                InformationInterruptResponse.MUTE);
        informationInterruptRequest.setPassengerRearMute(InformationInterruptResponse.ATTENUATE);
        assertEquals(informationInterruptRequest.getPassengerRearMute(),
                InformationInterruptResponse.ATTENUATE);
        informationInterruptRequest.setPassengerRearMute(InformationInterruptResponse.UNMUTE);
        assertEquals(informationInterruptRequest.getPassengerRearMute(),
                InformationInterruptResponse.UNMUTE);
        informationInterruptRequest.setPassengerRearMute(InformationInterruptResponse.NO_CHANGE);
        assertEquals(informationInterruptRequest.getPassengerRearMute(),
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
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setNaviControl(
                new InfoControl(speakerOutputInterrupt,
                        InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1,
                        InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                        InfoControl.VOLUME_GROUP_NAVIGATION));
        assertEquals(informationInterruptRequest.getNaviControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1);
        assertEquals(informationInterruptRequest.getNaviControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptRequest.getNaviControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_012_test_setNaviControl() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        InfoControl lNaviInfoControl = new InfoControl();
        lNaviInfoControl.setDriverFrontInterrupt(TestConstants.ILLEGAL_VALUE_1);
        lNaviInfoControl.setPassengerFrontInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        lNaviInfoControl.setDriverRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        lNaviInfoControl.setPassengerRearInterrupt(TestConstants.ILLEGAL_VALUE_1);
        lNaviInfoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        lNaviInfoControl.setPriorityType(InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        lNaviInfoControl.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO);
        informationInterruptRequest.setNaviControl(lNaviInfoControl);
        assertEquals(informationInterruptRequest.getNaviControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1);
        assertEquals(informationInterruptRequest.getNaviControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptRequest.getNaviControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
    }

    @Test
    public void MRL_1289_UT_013_test_getTelControl() {
        int[] speakerOutputInterrupt = new int[]{
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT
        };
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setTelControl(
                new InfoControl(speakerOutputInterrupt,
                        InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                        InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                        InfoControl.VOLUME_GROUP_NAVIGATION));
        assertEquals(informationInterruptRequest.getTelControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptRequest.getTelControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptRequest.getTelControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_014_test_setTelControl() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        InfoControl lTelInfoControl = new InfoControl();
        lTelInfoControl.setDriverFrontInterrupt(TestConstants.ILLEGAL_VALUE_1);
        lTelInfoControl.setPassengerFrontInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        lTelInfoControl.setDriverRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        lTelInfoControl.setPassengerRearInterrupt(TestConstants.ILLEGAL_VALUE_1);
        lTelInfoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        lTelInfoControl.setPriorityType(InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        lTelInfoControl.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        informationInterruptRequest.setTelControl(lTelInfoControl);
        assertEquals(informationInterruptRequest.getTelControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptRequest.getTelControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptRequest.getTelControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        informationInterruptRequest.setTelControl(null);
    }

    @Test
    public void MRL_1289_UT_015_test_getAlternateControl() {
        int[] speakerOutputInterrupt = new int[]{
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_NO_CHANGE,
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
        };
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setAlternateControl(
                new InfoControl(speakerOutputInterrupt,
                        InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT,
                        InfoControl.PRIORITY_TYPE_ENTERTAINMENT,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                        InfoControl.VOLUME_GROUP_NAVIGATION));
        assertEquals(informationInterruptRequest.getAlternateControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_NO_CHANGE);
        assertEquals(informationInterruptRequest.getAlternateControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptRequest.getAlternateControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_016_test_setAlternateControl() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        InfoControl lAlternateInfoControl = new InfoControl();
        lAlternateInfoControl.setDriverFrontInterrupt(TestConstants.ILLEGAL_VALUE_1);
        lAlternateInfoControl.setPassengerFrontInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        lAlternateInfoControl.setDriverRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        lAlternateInfoControl.setPassengerRearInterrupt(TestConstants.ILLEGAL_VALUE_1);
        lAlternateInfoControl.setCanAmpOut(TestConstants.ILLEGAL_VALUE_1);
        lAlternateInfoControl.setPriorityType(InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        lAlternateInfoControl.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        informationInterruptRequest.setAlternateControl(lAlternateInfoControl);
        assertEquals(informationInterruptRequest.getAlternateControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptRequest.getAlternateControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(informationInterruptRequest.getAlternateControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        informationInterruptRequest.setAlternateControl(null);
    }

    @Test
    public void MRL_1289_UT_017_test_getSubCmdValue() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        assertEquals(informationInterruptRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_REQUEST);
    }

    @Test
    public void MRL_1289_UT_018_test_createInformationInterruptRequest() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
    }

    @Test
    public void MRL_1289_UT_019_test_fillData() {

        int[] speakerOutputMuteUNMUTE = new int[]{
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE,
        };

        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMuteUNMUTE, naviInfoControl,
                telInfoControl, alternateInfoControl);

        assertEquals(informationInterruptRequest.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(informationInterruptRequest.getDriverFrontMute(), 0b00);
        assertEquals(informationInterruptRequest.getPassengerFrontMute(), 0b00);
        assertEquals(informationInterruptRequest.getDriverRearMute(), 0b00);
        assertEquals(informationInterruptRequest.getPassengerRearMute(), 0b00);

        assertEquals(informationInterruptRequest.getNaviControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(informationInterruptRequest.getNaviControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1);
        assertEquals(informationInterruptRequest.getNaviControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_NAV);
        assertEquals(informationInterruptRequest.getNaviControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT);
        assertEquals(informationInterruptRequest.getNaviControl().getVolumeGroup(),
                InfoControl.VOLUME_GROUP_NAVIGATION);

        assertEquals(informationInterruptRequest.getTelControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getTelControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptRequest.getTelControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_HFP_CALL_RCALL);
        assertEquals(informationInterruptRequest.getTelControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL);
        assertEquals(informationInterruptRequest.getTelControl().getVolumeGroup(),
                InfoControl.VOLUME_GROUP_TEL);

        assertEquals(informationInterruptRequest.getAlternateControl().getDriverFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getDriverRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT);
        assertEquals(informationInterruptRequest.getAlternateControl().getCanAmpOut(),
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertEquals(informationInterruptRequest.getAlternateControl().getPriorityType(),
                InfoControl.PRIORITY_TYPE_NAV);
        assertEquals(informationInterruptRequest.getAlternateControl().getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK);
        assertEquals(informationInterruptRequest.getAlternateControl().getVolumeGroup(),
                InfoControl.VOLUME_GROUP_NAVIGATION);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setNaviControlNullException() throws IllegalArgumentException {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setNaviControl(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setTelControlNullException() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setTelControl(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setAlternateControlNullException() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setAlternateControl(null);
    }

    @Test
    public void MRL_2547_UT_004_testEntertainmentOutToChar(){
        informationInterruptRequest = PowerMockito.spy(new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl));
        assertEquals('U', InformationInterruptRequest
                .entertainmentOutToChar(InformationInterruptRequest.UNMUTE));
        assertEquals('M', InformationInterruptRequest
                .entertainmentOutToChar(InformationInterruptRequest.MUTE));
        assertEquals('A', InformationInterruptRequest
                .entertainmentOutToChar(InformationInterruptRequest.ATTENUATE));
        assertEquals('-', InformationInterruptRequest
                .entertainmentOutToChar(InformationInterruptRequest.NO_CHANGE));
        assertEquals('?', InformationInterruptRequest.entertainmentOutToChar(0xff));
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_005_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setSequenceNumber(AbstractCommand
                .SEQUENCE_NUMBER_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_006_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setSequenceNumber(AbstractCommand
                .SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_007_setDriverFrontMuteExceptionLowerBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setDriverFrontMute(InformationInterruptRequest.UNMUTE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_008_setDriverFrontMuteExceptionUpperBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setDriverFrontMute(InformationInterruptRequest.NO_CHANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_009_setDriverRearMuteExceptionLowerBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setDriverRearMute(InformationInterruptRequest.UNMUTE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_010_setDriverRearMuteExceptionUpperBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setDriverRearMute(InformationInterruptRequest.NO_CHANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_011_setPassengerRearMuteExceptionLowerBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setPassengerRearMute(InformationInterruptRequest.UNMUTE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_013_setPassengerFrontMuteExceptionUpperBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setPassengerFrontMute(InformationInterruptRequest.NO_CHANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_014_setPassengerFrontMuteExceptionUpperBound()
            throws IllegalArgumentException
    {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        informationInterruptRequest.setPassengerFrontMute(InformationInterruptRequest.NO_CHANGE + 1);
    }

    @Test
    public void MRL_4623_UT_001_toString() {
        informationInterruptRequest = new InformationInterruptRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                speakerOutputMute, naviInfoControl,
                telInfoControl, alternateInfoControl);
        assertEquals(informationInterruptRequest.toString(),
                "SN: " + informationInterruptRequest.getSequenceNumber() + " Ent: "
                        + InformationInterruptRequest.entertainmentOutToChar(
                                informationInterruptRequest.getDriverFrontMute())
                        + InformationInterruptRequest.entertainmentOutToChar(
                                informationInterruptRequest.getPassengerFrontMute())
                        + InformationInterruptRequest.entertainmentOutToChar(
                                informationInterruptRequest.getDriverRearMute())
                        + InformationInterruptRequest.entertainmentOutToChar(
                                informationInterruptRequest.getPassengerRearMute())
                        + " INFO1(Navi): " + informationInterruptRequest.getNaviControl().toString()
                        + " INFO2(Tel): " + informationInterruptRequest.getTelControl().toString()
                        + " Alternate: " +
                        informationInterruptRequest.getAlternateControl().toString());
    }
}

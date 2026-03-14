/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static org.junit.Assert.assertEquals;

import android.media.AudioManager;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InfoControl;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeRequest;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioSourceIdUtil.class})
public class AudioSourceIdUtilTest {

    @Test
    public void MRL_2163_UT_001_test_getEntertainmentSpeakerOutput() {
        int[] expectedArray = {
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.MUTE
        };
        int[] expectedArray2 = {
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.ATTENUATE,
                InformationInterruptRequest.ATTENUATE,
                InformationInterruptRequest.ATTENUATE
        };
        int[] expectedArray3 = {
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.ATTENUATE,
                InformationInterruptRequest.ATTENUATE
        };
        int[] expectedArray4 = {
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE
        };
        int[] speakerArray = AudioSourceIdUtil.getEntertainmentSpeakerOutput(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL);
        Assert.assertArrayEquals(expectedArray, speakerArray);

        speakerArray = AudioSourceIdUtil.getEntertainmentSpeakerOutput(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK);
        Assert.assertArrayEquals(expectedArray2, speakerArray);

        speakerArray = AudioSourceIdUtil.getEntertainmentSpeakerOutput(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK);
        Assert.assertArrayEquals(expectedArray3, speakerArray);

        speakerArray = AudioSourceIdUtil.getEntertainmentSpeakerOutput(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
        Assert.assertArrayEquals(expectedArray4, speakerArray);

    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2163_UT_002_test_getPriority() {
        assertEquals(AudioSourceIdUtil.PRIORITY_SIGNAL_SOURCE,
                AudioSourceIdUtil.getPriority(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL));
        assertEquals(AudioSourceIdUtil.PRIORITY_ECALL,
                AudioSourceIdUtil.getPriority(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL));
        assertEquals(AudioSourceIdUtil.PRIORITY_VR, AudioSourceIdUtil.getPriority(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE));
        assertEquals(AudioSourceIdUtil.PRIORITY_HFP, AudioSourceIdUtil.getPriority(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU));
        assertEquals(AudioSourceIdUtil.PRIORITY_NAVI, AudioSourceIdUtil.getPriority(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK));
        assertEquals(AudioSourceIdUtil.PRIORITY_APP_TTS,
                AudioSourceIdUtil.getPriority(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS));
        assertEquals(AudioSourceIdUtil.PRIORITY_CONFIRMATION_TONES,
                AudioSourceIdUtil.getPriority(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION));
        assertEquals(AudioSourceIdUtil.PRIORITY_ALERT,
                AudioSourceIdUtil.getPriority(AudioSourceIdConstants.AUDIO_SOURCE_ALERT));
        assertEquals(AudioSourceIdUtil.PRIORITY_ENTERTAINMENT, AudioSourceIdUtil.getPriority(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA));
        AudioSourceIdUtil.getPriority(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_2163_UT_003_test_audioInfoDriverFrontById() {
        assertEquals(InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                AudioSourceIdUtil.audioInfoDriverFrontById(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT));
        assertEquals(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                AudioSourceIdUtil.audioInfoDriverFrontById(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA));
    }

    @Test
    public void MRL_2163_UT_004_test_getFadeoutTimeByAudioSourceId() {
        assertEquals(SourceChangeRequest.FADEOUT_MINIMUM_TIME,
                AudioSourceIdUtil.getFadeoutTimeByAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA));
        assertEquals(SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                AudioSourceIdUtil.getFadeoutTimeByAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL));
    }

    @Test
    public void MRL_2163_UT_005_test_is3rdPartySourceId() {
        assertEquals(true, AudioSourceIdUtil.is3rdPartySourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN));
        assertEquals(false, AudioSourceIdUtil.is3rdPartySourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL));
    }

    @Test
    public void MRL_2163_UT_006_test_getVolumeGroupByAudioSourceId() {
        assertEquals(InfoControl.VOLUME_GROUP_NAVIGATION,
                AudioSourceIdUtil.getVolumeGroupByAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK));
        assertEquals(InfoControl.VOLUME_GROUP_TEL, AudioSourceIdUtil.getVolumeGroupByAudioSourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL));
        assertEquals(InfoControl.VOLUME_GROUP_VR, AudioSourceIdUtil.getVolumeGroupByAudioSourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE));
        assertEquals(InfoControl.VOLUME_GROUP_RINGTONE,
                AudioSourceIdUtil.getVolumeGroupByAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI));
        assertEquals(InfoControl.VOLUME_GROUP_ENTERTAINMENT,
                AudioSourceIdUtil.getVolumeGroupByAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3));
    }

    @Test
    public void MRL_2163_UT_007_test_getCANAMPOutputForAudioSourceId() {
        assertEquals(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1,
                AudioSourceIdUtil.getCANAMPOutputForAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT));
        assertEquals(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                AudioSourceIdUtil.getCANAMPOutputForAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU));
        assertEquals(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT,
                AudioSourceIdUtil.getCANAMPOutputForAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3));
    }

    @Test
    public void MRL_2163_UT_008_test_getPriorityTypeForId() {
        assertEquals(AudioModeManager.PRIORITY_TYPE_ECALL, AudioSourceIdUtil.getPriorityTypeForId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL));
        assertEquals(AudioModeManager.PRIORITY_TYPE_NAV, AudioSourceIdUtil.getPriorityTypeForId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK));
        assertEquals(AudioModeManager.PRIORITY_TYPE_VR, AudioSourceIdUtil.getPriorityTypeForId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE));
        assertEquals(AudioModeManager.PRIORITY_TYPE_HFP, AudioSourceIdUtil.getPriorityTypeForId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME));
        assertEquals(AudioModeManager.PRIORITY_TYPE_APP_TTS, AudioSourceIdUtil.getPriorityTypeForId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK));
        assertEquals(AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT,
                AudioSourceIdUtil.getPriorityTypeForId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3));
    }

    @Test
    public void MRL_2163_UT_009_test_getBackupByAudioSourceId() {
        assertEquals(SourceChangeRequest.BACKUP_ENABLE, AudioSourceIdUtil.getBackupByAudioSourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3));
        assertEquals(SourceChangeRequest.BACKUP_DISABLE, AudioSourceIdUtil.getBackupByAudioSourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK));
    }

    @Test
    public void MRL_2163_UT_010_test_audioSourceTypeById() {
        assertEquals(AudioModeManager.AUDIOSOURCE_TYPE_SIGNAL_SOURCE,
                AudioSourceIdUtil.audioSourceTypeById(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL));
        assertEquals(AudioModeManager.AUDIOSOURCE_TYPE_CONFIRMATION_TONE,
                AudioSourceIdUtil.audioSourceTypeById(
                        AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION));
        assertEquals(AudioModeManager.AUDIOSOURCE_TYPE_ALERT,
                AudioSourceIdUtil.audioSourceTypeById(AudioSourceIdConstants.AUDIO_SOURCE_ALERT));
        assertEquals(AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION,
                AudioSourceIdUtil.audioSourceTypeById(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN));
        assertEquals(AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdUtil.audioSourceTypeById(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3));
    }

    @Test
    public void MRL_2163_UT_011_test_getMcpuOutputForAudioSourceId() {
        assertEquals(AudioSourceIdUtil.OUTPUT_ENT, AudioSourceIdUtil.getMcpuOutputForAudioSourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3));
        assertEquals(AudioSourceIdUtil.OUTPUT_ALTERNATE,
                AudioSourceIdUtil.getMcpuOutputForAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK));
        assertEquals(AudioSourceIdUtil.OUTPUT_INFO1,
                AudioSourceIdUtil.getMcpuOutputForAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT));
        assertEquals(AudioSourceIdUtil.OUTPUT_INFO2,
                AudioSourceIdUtil.getMcpuOutputForAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL));
        assertEquals(AudioSourceIdUtil.OUTPUT_NO_OUTPUT,
                AudioSourceIdUtil.getMcpuOutputForAudioSourceId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM));
    }

    @Test
    public void audioInfoPassFrontById() {
        assertEquals(InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                AudioSourceIdUtil.audioInfoPassFrontById(
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL));
        assertEquals(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                AudioSourceIdUtil.audioInfoPassFrontById(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO));
    }

    @Test
    public void MRL_2547_UT_001_audioInfoDriverRearById() {
        assertEquals(InfoControl.INTERRUPT_SOUND_IS_OUTPUT,
                AudioSourceIdUtil.audioInfoDriverRearById(
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL));
        assertEquals(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                AudioSourceIdUtil.audioInfoDriverRearById(
                        AudioSourceIdConstants.AUDIO_SOURCE_OFF));
    }

    @Test
    public void MRL_2547_UT_002_audioInfoPassRearById() {
        assertEquals(InfoControl.INTERRUPT_SOUND_IS_OUTPUT, AudioSourceIdUtil.audioInfoPassRearById(
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL));
        assertEquals(InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT,
                AudioSourceIdUtil.audioInfoPassRearById(
                        AudioSourceIdConstants.AUDIO_SOURCE_OFF));
    }

    @Test
    public void MRL_5645_UT_01_test_getAudioFocusLossForAudioSourceId() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN;
        Assert.assertEquals(AudioManager.AUDIOFOCUS_LOSS,
                AudioSourceIdUtil.getAudioFocusLossForAudioSourceId(audioSourceId));

        audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT;
        Assert.assertEquals(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                AudioSourceIdUtil.getAudioFocusLossForAudioSourceId(audioSourceId));

        audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK;
        Assert.assertEquals(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK,
                AudioSourceIdUtil.getAudioFocusLossForAudioSourceId(audioSourceId));

        audioSourceId = TestConstants.ILLEGAL_VALUE_1;
        Assert.assertEquals(AudioManager.AUDIOFOCUS_NONE,
                AudioSourceIdUtil.getAudioFocusLossForAudioSourceId(audioSourceId));
    }

    @Test
    public void MRL_9198_UT_01_test_getEntertainmentSpeakerOutput_SiriEfm() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR;
        int[] speakerArray = new int[]{
                InformationInterruptRequest.ATTENUATE,
                InformationInterruptRequest.ATTENUATE,
                InformationInterruptRequest.ATTENUATE,
                InformationInterruptRequest.ATTENUATE
        };
        Assert.assertArrayEquals(speakerArray,
                AudioSourceIdUtil.getEntertainmentSpeakerOutput(audioSourceId));
    }

    @Test
    public void MRL_9198_UT_02_test_getEntertainmentSpeakerOutput_BT_VR() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR;
        int[] speakerArray = new int[]{
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.MUTE,
                InformationInterruptRequest.MUTE
        };
        Assert.assertArrayEquals(speakerArray,
                AudioSourceIdUtil.getEntertainmentSpeakerOutput(audioSourceId));
    }

    @Test
    public void MRL_27739_UT_01_test_getVolumeGroupOfSiriEfm() {
        int siriEfm = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR;
        int btVR = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR;

        assertEquals(InfoControl.VOLUME_GROUP_VR,
                AudioSourceIdUtil.getVolumeGroupByAudioSourceId(siriEfm));
        assertEquals(InfoControl.VOLUME_GROUP_VR,
                AudioSourceIdUtil.getVolumeGroupByAudioSourceId(btVR));
    }

    @Test
    public void CACAQ_21922_UT_01_getPriority_for_AlexaWakeupWord() {
        assertEquals(AudioSourceIdUtil.PRIORITY_WAKEUPWORD, AudioSourceIdUtil.getPriority(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD));
    }

    @Test
    public void CACAQ_21922_UT_02_getPriorityForId_for_AlexaWakeupWord() {
        assertEquals(AudioModeManager.PRIORITY_TYPE_WAKEUPWORD_ALEXA,
                AudioSourceIdUtil.getPriorityTypeForId(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD));
    }
}

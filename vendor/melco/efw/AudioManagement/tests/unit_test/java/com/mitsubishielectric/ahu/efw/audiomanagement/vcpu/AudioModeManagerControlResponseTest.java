/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeManagerControlResponse.class})
public class AudioModeManagerControlResponseTest {

    @Test
    public void MRL_1289_UT_001_test_getAudioMode() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setAudioMode(
                AudioModeManagerControlResponse.AUDIO_MODE_OFF);
        assertEquals(audioModeManagerControlResponse.getAudioMode(),
                AudioModeManagerControlResponse.AUDIO_MODE_OFF);

    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setAudioMode() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setAudioMode(AudioModeManagerControlResponse.AUDIO_MODE_ON);
        assertEquals(audioModeManagerControlResponse.getAudioMode(),
                AudioModeManagerControlResponse.AUDIO_MODE_ON);
        audioModeManagerControlResponse.setAudioMode(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getVolumeLevelEntertainment() {
        final int TEST_VOLUME_LEVEL = 3;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelEntertainment(TEST_VOLUME_LEVEL);
        assertEquals(audioModeManagerControlResponse.getVolumeLevelEntertainment(), TEST_VOLUME_LEVEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_004_test_setVolumeLevelEntertainment() {
        final int TEST_VOLUME_LEVEL = 3;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelEntertainment(TEST_VOLUME_LEVEL);
        assertEquals(audioModeManagerControlResponse.getVolumeLevelEntertainment(), TEST_VOLUME_LEVEL);
        audioModeManagerControlResponse.setVolumeLevelEntertainment(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_005_test_getVolumeLevelNavi() {
        final int TEST_VOLUME_LEVEL = 5;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelNavi(TEST_VOLUME_LEVEL);
        assertEquals(audioModeManagerControlResponse.getVolumeLevelNavi(), TEST_VOLUME_LEVEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_006_test_setVolumeLevelNavi() {
        final int TEST_VOLUME_LEVEL = 5;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelNavi(TEST_VOLUME_LEVEL);
        assertEquals(audioModeManagerControlResponse.getVolumeLevelNavi(), TEST_VOLUME_LEVEL);
        audioModeManagerControlResponse.setVolumeLevelNavi(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_007_test_getVolumeLevelTel() {
        final int TEST_VOLUME_LEVEL = 5;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelTel(TEST_VOLUME_LEVEL);
        assertEquals(audioModeManagerControlResponse.getVolumeLevelTel(), TEST_VOLUME_LEVEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_008_test_setVolumeLevelTel() {
        final int TEST_VOLUME_LEVEL = 5;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelTel(TEST_VOLUME_LEVEL);
        assertEquals(audioModeManagerControlResponse.getVolumeLevelTel(), TEST_VOLUME_LEVEL);
        audioModeManagerControlResponse.setVolumeLevelTel(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_009_test_getVolumeLevelVR() {
        final int TEST_VOLUME_LEVEL = 10;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelVR(TEST_VOLUME_LEVEL);
        assertEquals(audioModeManagerControlResponse.getVolumeLevelVR(), TEST_VOLUME_LEVEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_010_test_setVolumeLevelVR() {
        final int TEST_VOLUME_LEVEL = 10;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelVR(TEST_VOLUME_LEVEL);
        assertEquals(audioModeManagerControlResponse.getVolumeLevelVR(), TEST_VOLUME_LEVEL);
        audioModeManagerControlResponse.setVolumeLevelVR(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_011_test_getCurrentVolumeGroup() {
        final int TEST_VOLUME_GROUP = 1;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeGroup(TEST_VOLUME_GROUP);
        assertEquals(audioModeManagerControlResponse.getVolumeGroup(), TEST_VOLUME_GROUP);
    }

    @Test
    public void MRL_1289_UT_012_test_setCurrentVolumeGroup() {
        final int TEST_VOLUME_GROUP = 1;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeGroup(TEST_VOLUME_GROUP);
        assertEquals(audioModeManagerControlResponse.getVolumeGroup(), TEST_VOLUME_GROUP);
    }

    @Test
    public void MRL_1289_UT_013_test_getMuteState() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setMuteState(
                AudioModeManagerControlResponse.MUTE_STATE_OFF);
        assertEquals(audioModeManagerControlResponse.getMuteState(),
                AudioModeManagerControlResponse.MUTE_STATE_OFF);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_014_test_setMuteState() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setMuteState(AudioModeManagerControlResponse.MUTE_STATE_ON);
        assertEquals(audioModeManagerControlResponse.getMuteState(),
                AudioModeManagerControlResponse.MUTE_STATE_ON);
        audioModeManagerControlResponse.setMuteState(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_015_test_getLastAudioInfo() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setLastAudioInfo(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
        assertEquals(audioModeManagerControlResponse.getLastAudioInfo(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
    }

    @Test
    public void MRL_1289_UT_016_test_setLastAudioInfo() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setLastAudioInfo(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO);
        assertEquals(audioModeManagerControlResponse.getLastAudioInfo(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO);
    }

    @Test
    public void MRL_1289_UT_017_test_getSignalSourceStatus() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setSignalSourceStatus(
                AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_ACTIVE);
        assertEquals(audioModeManagerControlResponse.getSignalSourceStatus(),
                AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_ACTIVE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_018_test_setSignalSourceStatus() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setSignalSourceStatus(
                AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_NOT_ACTIVE);
        assertEquals(audioModeManagerControlResponse.getSignalSourceStatus(),
                AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_NOT_ACTIVE);
        audioModeManagerControlResponse.setSignalSourceStatus(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_019_test_getSubCmdValue() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        assertEquals(audioModeManagerControlResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE);
    }

    @Test
    public void MRL_1289_UT_020_test_createAudioModeManagerControlResponse() {
        final int VOLUME_LEVEL = 10;
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE;
        command.data = new byte[]{
                AudioModeManagerControlResponse.AUDIO_MODE_ON,
                VOLUME_LEVEL,
                VOLUME_LEVEL,
                VOLUME_LEVEL,
                VOLUME_LEVEL,
                VOLUME_LEVEL,
                AbstractVolumeGroupCommand.VOLUME_GROUP_ENTERTAINMENT,
                AudioModeManagerControlResponse.MUTE_STATE_ON,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_ACTIVE
        };

        new AudioModeManagerControlResponse(command);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setVolumeLevelRingtone() {
        final int TEST_VOLUME_LEVEL = 0;
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelRingtone(TEST_VOLUME_LEVEL);
        assertEquals(TEST_VOLUME_LEVEL, audioModeManagerControlResponse.getVolumeLevelRingtone());
        audioModeManagerControlResponse.setVolumeLevelRingtone(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setVolumeLevelRingtone() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelRingtone(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setVolumeLevelVR() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelVR(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setVolumeLevelTel() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelTel(TestConstants.ILLEGAL_VALUE_1);

    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_005_test_setVolumeLevelNavi() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelNavi(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_006_test_setVolumeLevelEntertainment() {
        AudioModeManagerControlResponse audioModeManagerControlResponse =
                new AudioModeManagerControlResponse();
        audioModeManagerControlResponse.setVolumeLevelEntertainment(TestConstants.ILLEGAL_VALUE_1);
    }
}
/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioSettingNotification.class})
public class AudioSettingNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getFaderLevel() {
        final int TEST_FADER_LEVEL = 6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setFaderLevel(TEST_FADER_LEVEL);
        assertEquals(audioSettingNotification.getFaderLevel(), TEST_FADER_LEVEL);
    }

    @Test
    public void MRL_1289_UT_002_test_setFaderLevel() {
        final int TEST_FADER_LEVEL_0 = 0;
        final int TEST_FADER_LEVEL_1 = 1;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setFaderLevel(TEST_FADER_LEVEL_1);
        assertEquals(audioSettingNotification.getFaderLevel(), TEST_FADER_LEVEL_1);
        audioSettingNotification.setFaderLevel(TEST_FADER_LEVEL_0);
        assertEquals(audioSettingNotification.getFaderLevel(), TEST_FADER_LEVEL_0);
    }

    @Test
    public void MRL_1289_UT_003_test_getBalanceLevel() {
        final int TEST_BALANCE_LEVEL = 6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setBalanceLevel(TEST_BALANCE_LEVEL);
        assertEquals(audioSettingNotification.getBalanceLevel(), TEST_BALANCE_LEVEL);
    }

    @Test
    public void MRL_1289_UT_004_test_setBalanceLevel() {
        final int TEST_BALANCE_LEVEL_0 = 0;
        final int TEST_BALANCE_LEVEL_1 = -6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setBalanceLevel(TEST_BALANCE_LEVEL_1);
        assertEquals(audioSettingNotification.getBalanceLevel(), TEST_BALANCE_LEVEL_1);
        audioSettingNotification.setBalanceLevel(TEST_BALANCE_LEVEL_0);
        assertEquals(audioSettingNotification.getBalanceLevel(), TEST_BALANCE_LEVEL_0);
    }

    @Test
    public void MRL_1289_UT_005_test_getBassLevel() {
        final int TEST_BASS_LEVEL = 6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setBassLevel(TEST_BASS_LEVEL);
        assertEquals(audioSettingNotification.getBassLevel(), TEST_BASS_LEVEL);
    }

    @Test
    public void MRL_1289_UT_006_test_setBassLevel() {
        final int TEST_BASS_LEVEL_0 = 0;
        final int TEST_BASS_LEVEL_1 = -6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setBassLevel(TEST_BASS_LEVEL_1);
        assertEquals(audioSettingNotification.getBassLevel(), TEST_BASS_LEVEL_1);
        audioSettingNotification.setBassLevel(TEST_BASS_LEVEL_0);
        assertEquals(audioSettingNotification.getBassLevel(), TEST_BASS_LEVEL_0);
    }

    @Test
    public void MRL_1289_UT_007_test_getMidLevel() {
        final int TEST_MID_LEVEL = 6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setMidLevel(TEST_MID_LEVEL);
        assertEquals(audioSettingNotification.getMidLevel(), TEST_MID_LEVEL);
    }

    @Test
    public void MRL_1289_UT_008_test_setMidLevel() {
        final int TEST_MID_LEVEL_0 = 0;
        final int TEST_MID_LEVEL_1 = -6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setMidLevel(TEST_MID_LEVEL_1);
        assertEquals(audioSettingNotification.getMidLevel(), TEST_MID_LEVEL_1);
        audioSettingNotification.setMidLevel(TEST_MID_LEVEL_0);
        assertEquals(audioSettingNotification.getMidLevel(), TEST_MID_LEVEL_0);
    }

    @Test
    public void MRL_1289_UT_009_test_getTrebleLevel() {
        final int TEST_TREBLE_LEVEL = 6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setTrebleLevel(TEST_TREBLE_LEVEL);
        assertEquals(audioSettingNotification.getTrebleLevel(), TEST_TREBLE_LEVEL);
    }

    @Test
    public void MRL_1289_UT_010_test_setTrebleLevel() {
        final int TEST_TREBLE_LEVEL_0 = 0;
        final int TEST_TREBLE_LEVEL_1 = -6;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setTrebleLevel(TEST_TREBLE_LEVEL_1);
        assertEquals(audioSettingNotification.getTrebleLevel(), TEST_TREBLE_LEVEL_1);
        audioSettingNotification.setTrebleLevel(TEST_TREBLE_LEVEL_0);
        assertEquals(audioSettingNotification.getTrebleLevel(), TEST_TREBLE_LEVEL_0);
    }

    @Test
    public void MRL_1289_UT_011_test_getSpeedControlVolume() {
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setSpeedControlVolume(
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1);
        assertEquals(audioSettingNotification.getSpeedControlVolume(),
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1);
    }

    @Test
    public void MRL_1289_UT_012_test_setSpeedControlVolume() {
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setSpeedControlVolume(
                AudioSettingNotification.SPEED_CONTROL_VOLUME_OFF);
        assertEquals(audioSettingNotification.getSpeedControlVolume(),
                AudioSettingNotification.SPEED_CONTROL_VOLUME_OFF);
        audioSettingNotification.setSpeedControlVolume(
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1);
        assertEquals(audioSettingNotification.getSpeedControlVolume(),
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1);
        audioSettingNotification.setSpeedControlVolume(
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL2);
        assertEquals(audioSettingNotification.getSpeedControlVolume(),
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL2);
        audioSettingNotification.setSpeedControlVolume(
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL3);
        assertEquals(audioSettingNotification.getSpeedControlVolume(),
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL3);
    }

    @Test
    public void MRL_1289_UT_013_test_getSurroundSound() {
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setSurroundSound(AudioSettingNotification.SURROUND_SOUND_NONE);
        assertEquals(audioSettingNotification.getSurroundSound(),
                AudioSettingNotification.SURROUND_SOUND_NONE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_014_test_setSurroundSound() {
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setSurroundSound(AudioSettingNotification.SURROUND_SOUND_ON);
        assertEquals(audioSettingNotification.getSurroundSound(),
                AudioSettingNotification.SURROUND_SOUND_ON);
        audioSettingNotification.setSurroundSound(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_015_test_getSurroundSound() {
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setSurroundSound(AudioSettingNotification.SURROUND_SOUND_OFF);
        assertEquals(audioSettingNotification.getSurroundSound(),
                AudioSettingNotification.SURROUND_SOUND_OFF);
    }

    @Test
    public void MRL_1289_UT_015_test_getLoudness() {
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setLoudness(AudioSettingNotification.LOUDNESS_ON);
        assertEquals(audioSettingNotification.getLoudness(), AudioSettingNotification.LOUDNESS_ON);
    }

    @Test
    public void MRL_1289_UT_016_test_setLoudness() {
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setLoudness(AudioSettingNotification.LOUDNESS_OFF);
        assertEquals(audioSettingNotification.getLoudness(), AudioSettingNotification.LOUDNESS_OFF);
        audioSettingNotification.setLoudness(AudioSettingNotification.LOUDNESS_ON);
        assertEquals(audioSettingNotification.getLoudness(), AudioSettingNotification.LOUDNESS_ON);
        audioSettingNotification.setLoudness(AudioSettingNotification.LOUDNESS_NONE);
        assertEquals(audioSettingNotification.getLoudness(), AudioSettingNotification.LOUDNESS_NONE);
    }

    @Test
    public void MRL_1289_UT_017_test_getAuxVolumeOffset() {
        final int TEST_AUX_OFFSET = 2;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setAuxVolumeOffset(TEST_AUX_OFFSET);
        assertEquals(audioSettingNotification.getAuxVolumeOffset(), TEST_AUX_OFFSET);
    }

    @Test
    public void MRL_1289_UT_018_test_setAuxVolumeOffset() {
        final int TEST_AUX_OFFSET_0 = 0;
        final int TEST_AUX_OFFSET_1 = -2;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setAuxVolumeOffset(TEST_AUX_OFFSET_1);
        assertEquals(audioSettingNotification.getAuxVolumeOffset(), TEST_AUX_OFFSET_1);
        audioSettingNotification.setAuxVolumeOffset(TEST_AUX_OFFSET_0);
        assertEquals(audioSettingNotification.getAuxVolumeOffset(), TEST_AUX_OFFSET_0);
    }

    @Test
    public void MRL_19157_UT_01_test_setAuxVolumeAbsent() {
        final int TEST_AUX_OFFSET = AudioSettingNotification.AUX_ABSENT;
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setAuxVolumeOffset(TEST_AUX_OFFSET);
        assertEquals(audioSettingNotification.getAuxVolumeOffset(), TEST_AUX_OFFSET);
    }

    @Test
    public void MRL_1289_UT_019_test_getSubCmdValue() {
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        assertEquals(audioSettingNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION);
    }

    @Test
    public void MRL_1289_UT_020_test_createAudioSettingNotification() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION;
        command.data = new byte[]{
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_1,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_2,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_1,
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1,

                AudioSettingNotification.SURROUND_SOUND_NONE,
                AudioSettingNotification.LOUDNESS_OFF,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_2,
        };

        AudioSettingNotification audioSettingNotification = new AudioSettingNotification(command);

        assertEquals(audioSettingNotification.getFaderLevel(), TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettingNotification.getBalanceLevel(), TestConstants.STANDARD_AUDIO_SETTING_VALUE_1);
        assertEquals(audioSettingNotification.getBassLevel(), TestConstants.STANDARD_AUDIO_SETTING_VALUE_2);
        assertEquals(audioSettingNotification.getMidLevel(), TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettingNotification.getTrebleLevel(), TestConstants.STANDARD_AUDIO_SETTING_VALUE_1);
        assertEquals(audioSettingNotification.getSpeedControlVolume(),
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1);
        assertEquals(audioSettingNotification.getSurroundSound(),
                AudioSettingNotification.SURROUND_SOUND_NONE);
        assertEquals(audioSettingNotification.getLoudness(), AudioSettingNotification.LOUDNESS_OFF);
        assertEquals(audioSettingNotification.getAuxVolumeOffset(), TestConstants.STANDARD_AUDIO_SETTING_VALUE_2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setFaderLevelExceptionLowerBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setFaderLevel(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setFaderLevelExceptionUpperBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setFaderLevel(-TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setBalanceLevelExceptionLowerBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setBalanceLevel(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setBalanceLevelExceptionUpperBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setBalanceLevel(-TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_005_test_setBassLevelExceptionLowerBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setBassLevel(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_006_test_setBassLevelExceptionUpperBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setBassLevel(-TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_005_test_setMidLevel_ExceptionLowerBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setMidLevel(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_006_test_setMidLevelExceptionUpperBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setMidLevel(-TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_005_test_setTrebleLevelExceptionLowerBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setTrebleLevel(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_006_test_setTrebleLevelExceptionUpperBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setTrebleLevel(-TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_007_test_setSpeedControlVolumeExceptionLowerBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setSpeedControlVolume(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_008_test_setSpeedControlVolumeExceptionUpperBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setSpeedControlVolume(-TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_009_test_setLoudnessExceptionLowerBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setLoudness(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_010_test_setLoudnessExceptionUpperBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setLoudness(-TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_011_test_setAuxVolumeOffsetExceptionLowerBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setAuxVolumeOffset(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_012_test_setAuxVolumeOffsetExceptionUpperBound()
            throws IllegalArgumentException{
        AudioSettingNotification audioSettingNotification = new AudioSettingNotification();
        audioSettingNotification.setAuxVolumeOffset(-TestConstants.ILLEGAL_VALUE_1);
    }
}

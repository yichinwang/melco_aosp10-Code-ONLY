/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand
        .SEQUENCE_NUMBER_BOTTOM_RANGE;
import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand
        .SEQUENCE_NUMBER_TOP_RANGE;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SourceChangeRequest.class})
public class SourceChangeRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_MINIMUM_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        assertEquals(sourceChangeRequest.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        sourceChangeRequest.setSequenceNumber(SEQUENCE_NUMBER_BOTTOM_RANGE);
        assertEquals(sourceChangeRequest.getSequenceNumber(), SEQUENCE_NUMBER_BOTTOM_RANGE);
        sourceChangeRequest.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE);
        assertEquals(sourceChangeRequest.getSequenceNumber(), SEQUENCE_NUMBER_TOP_RANGE);
    }

    @Test
    public void MRL_1289_UT_003_test_getAudioSourceId() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_MINIMUM_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        assertEquals(sourceChangeRequest.getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO);
    }

    @Test
    public void MRL_1289_UT_004_test_setAudioSourceId() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_MINIMUM_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        sourceChangeRequest.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
        assertEquals(sourceChangeRequest.getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
    }

    @Test
    public void MRL_1289_UT_005_test_getFadeoutTime() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        assertEquals(sourceChangeRequest.getFadeoutTime(),
                SourceChangeRequest.FADEOUT_DEFAULT_TIME);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_006_test_setFadeoutTime() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        sourceChangeRequest.setFadeoutTime(SourceChangeRequest.FADEOUT_DEFAULT_TIME);
        assertEquals(sourceChangeRequest.getFadeoutTime(), SourceChangeRequest.FADEOUT_DEFAULT_TIME);
        sourceChangeRequest.setFadeoutTime(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_007_test_getBackup() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        assertEquals(sourceChangeRequest.getBackup(), SourceChangeRequest.BACKUP_ENABLE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_008_test_setBackup() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        sourceChangeRequest.setBackup(SourceChangeRequest.BACKUP_DISABLE);
        assertEquals(sourceChangeRequest.getBackup(), SourceChangeRequest.BACKUP_DISABLE);
        sourceChangeRequest.setBackup(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_009_test_getSubCmdValue() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_MINIMUM_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        assertEquals(sourceChangeRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_REQUEST);
    }

    @Test
    public void MRL_1289_UT_010_test_fillData() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                SourceChangeRequest.FADEOUT_MINIMUM_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        byte[] expected = {
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                SourceChangeRequest.FADEOUT_MINIMUM_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE
        };
        Assert.assertArrayEquals(sourceChangeRequest.data, expected);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        sourceChangeRequest.setSequenceNumber(SEQUENCE_NUMBER_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException{
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        sourceChangeRequest.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test
    public void MRL_33081_UT_001_test_getSetIsKeepMuteState() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        sourceChangeRequest.setIsKeepMuteState(SourceChangeRequest.IS_KEEP_MUTE_STATE_TRUE);
        assertEquals(SourceChangeRequest.IS_KEEP_MUTE_STATE_TRUE,
                sourceChangeRequest.getIsKeepMuteState());
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_33081_UT_002_test_setIsKeepMuteStateIllegalArgumentException() {
        SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                SourceChangeRequest.FADEOUT_DEFAULT_TIME,
                SourceChangeRequest.BACKUP_ENABLE,
                SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
        sourceChangeRequest.setIsKeepMuteState(TestConstants.ILLEGAL_VALUE_1);
    }
}
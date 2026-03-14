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
import static org.junit.Assert.assertFalse;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeControlRequest.class})
public class AudioModeControlRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        AudioModeControlRequest audioModeControlRequest = new AudioModeControlRequest(0x05,
                AudioModeControlRequest.AUDIO_MODE_OFF);
        assertEquals(audioModeControlRequest.getSequenceNumber(), 0x05);

    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        AudioModeControlRequest audioModeControlRequest =
                new AudioModeControlRequest(SEQUENCE_NUMBER_BOTTOM_RANGE,
                AudioModeControlRequest.AUDIO_MODE_OFF);
        assertEquals(audioModeControlRequest.getSequenceNumber(), SEQUENCE_NUMBER_BOTTOM_RANGE);
        audioModeControlRequest.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE);
        assertEquals(audioModeControlRequest.getSequenceNumber(), SEQUENCE_NUMBER_TOP_RANGE);
    }

    @Test
    public void MRL_1289_UT_003_test_getAudioMode() {
        AudioModeControlRequest audioModeControlRequest = new AudioModeControlRequest(0x0f,
                AudioModeControlRequest.AUDIO_MODE_ON);
        assertEquals(audioModeControlRequest.getAudioMode(), AudioModeControlRequest.AUDIO_MODE_ON);
        assertFalse(
                audioModeControlRequest.getAudioMode() == AudioModeControlRequest.AUDIO_MODE_OFF);
    }

    @Test
    public void MRL_1289_UT_004_test_setAudioMode() {
        AudioModeControlRequest audioModeControlRequest = new AudioModeControlRequest(0x01,
                AudioModeControlRequest.AUDIO_MODE_OFF);
        audioModeControlRequest.setAudioMode(AudioModeControlRequest.AUDIO_MODE_OFF);
        assertEquals(audioModeControlRequest.getAudioMode(),
                AudioModeControlRequest.AUDIO_MODE_OFF);
        assertFalse(
                audioModeControlRequest.getAudioMode()
                        == AudioModeControlRequest.AUDIO_MODE_ON);
        audioModeControlRequest.setAudioMode(AudioModeControlRequest.AUDIO_MODE_ON);
        assertEquals(audioModeControlRequest.getAudioMode(),
                AudioModeControlRequest.AUDIO_MODE_ON);
        assertFalse(
                audioModeControlRequest.getAudioMode()
                        == AudioModeControlRequest.AUDIO_MODE_OFF);
        audioModeControlRequest.setAudioMode(AudioModeControlRequest
                .AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT);
        assertEquals(audioModeControlRequest.getAudioMode(),
                AudioModeControlRequest.AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT);
        assertFalse(
                audioModeControlRequest.getAudioMode()
                        == AudioModeControlRequest.AUDIO_MODE_OFF);
        assertFalse(
                audioModeControlRequest.getAudioMode()
                        == AudioModeControlRequest.AUDIO_MODE_ON);

    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        AudioModeControlRequest audioModeControlRequest = new AudioModeControlRequest(0x05,
                AudioModeControlRequest.AUDIO_MODE_OFF);
        assertEquals(audioModeControlRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MODE_CONTROL_REQUEST);
        assertFalse(audioModeControlRequest.getSubCmdValue()
                == VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException{
        AudioModeControlRequest audioModeControlRequest =
                new AudioModeControlRequest(SEQUENCE_NUMBER_BOTTOM_RANGE,
                        AudioModeControlRequest.AUDIO_MODE_OFF);
        audioModeControlRequest.setSequenceNumber(SEQUENCE_NUMBER_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException{
        AudioModeControlRequest audioModeControlRequest =
                new AudioModeControlRequest(SEQUENCE_NUMBER_TOP_RANGE,
                        AudioModeControlRequest.AUDIO_MODE_OFF);
        audioModeControlRequest.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setAudioModeExceptionLowerBound()
            throws IllegalArgumentException{
        AudioModeControlRequest audioModeControlRequest =
                new AudioModeControlRequest(0x01,
                AudioModeControlRequest.AUDIO_MODE_OFF);
        audioModeControlRequest.setAudioMode(AudioModeControlRequest.AUDIO_MODE_OFF - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setAudioModeExceptionUpperBound()
            throws IllegalArgumentException{
        AudioModeControlRequest audioModeControlRequest =
                new AudioModeControlRequest(0x01,
                AudioModeControlRequest.AUDIO_MODE_OFF);
        audioModeControlRequest.setAudioMode(AudioModeControlRequest
                .AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT + 1);
    }
}
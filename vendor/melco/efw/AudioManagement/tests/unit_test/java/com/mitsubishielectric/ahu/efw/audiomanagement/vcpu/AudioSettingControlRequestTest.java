/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioSettingControlRequest.class})
public class AudioSettingControlRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getRequestParameter() {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_LOUDNESS, 0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_LOUDNESS);
    }

    @Test
    public void MRL_1289_UT_002_test_setRequestParameter() throws IllegalArgumentException {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_FADER_LEVEL, 0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_FADER_LEVEL);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_BALANCE_LEVEL,0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_BALANCE_LEVEL);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_BASS_LEVEL,0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_BASS_LEVEL);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_MID_LEVEL,0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_MID_LEVEL);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_TREBLE_LEVEL,0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_TREBLE_LEVEL);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_SPEED_CONTROL,0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_SPEED_CONTROL);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_SURROUND_SOUND,0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_SURROUND_SOUND);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_LOUDNESS,0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_LOUDNESS);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_AUX_VOLUME_OFFSET,0x00);
        assertEquals(audioSettingControlRequest.getRequestParameter(),
                AudioSettingControlRequest.REQUEST_AUX_VOLUME_OFFSET);
    }

    @Test
    public void MRL_1289_UT_003_test_getValue() {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_LOUDNESS, 0x00);
        assertEquals(audioSettingControlRequest.getValue(), 0x00);
    }

    @Test
    public void MRL_1289_UT_004_test_setValue() {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_LOUDNESS, 0x00);
        audioSettingControlRequest.setValue(0x01);
    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_LOUDNESS, 0x00);
        assertEquals(audioSettingControlRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_SETTING_CONTROL_REQUEST);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setValueExceptionLowerBound()
            throws IllegalArgumentException {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_LOUDNESS, 0x00);
        audioSettingControlRequest.setValue(-0xFF);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setValueExceptionUpperBound()
            throws IllegalArgumentException {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_LOUDNESS, 0x00);
        audioSettingControlRequest.setValue(0xFF);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setRequestParameterExceptionLowerBound()
            throws IllegalArgumentException {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_LOUDNESS, 0x00);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_FADER_LEVEL - 1,0x00);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setRequestParameterExceptionUpperBound()
            throws IllegalArgumentException {
        AudioSettingControlRequest audioSettingControlRequest = new AudioSettingControlRequest(
                AudioSettingControlRequest.REQUEST_LOUDNESS, 0x00);
        audioSettingControlRequest.setRequestParameter(
                AudioSettingControlRequest.REQUEST_AUX_VOLUME_OFFSET + 1,0x00);
    }
}
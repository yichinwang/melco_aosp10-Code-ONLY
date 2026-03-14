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

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeStateNotification.class})
public class AudioModeStateNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(audioModeStateNotification.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setSequenceNumber(SEQUENCE_NUMBER_BOTTOM_RANGE);
        assertEquals(audioModeStateNotification.getSequenceNumber(), SEQUENCE_NUMBER_BOTTOM_RANGE);
        assertFalse(audioModeStateNotification.getSequenceNumber() ==
                SEQUENCE_NUMBER_TOP_RANGE);
        audioModeStateNotification.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE);
        assertEquals(audioModeStateNotification.getSequenceNumber(), SEQUENCE_NUMBER_TOP_RANGE);
        assertFalse(audioModeStateNotification.getSequenceNumber() ==
                SEQUENCE_NUMBER_BOTTOM_RANGE);
    }

    @Test
    public void MRL_1289_UT_003_test_getAudioMode() {
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setAudioMode(AudioModeStateNotification.AUDIO_MODE_OFF);
        assertEquals(audioModeStateNotification.getAudioMode(),
                AudioModeStateNotification.AUDIO_MODE_OFF);
        assertFalse(audioModeStateNotification.getAudioMode()
                == AudioModeStateNotification.AUDIO_MODE_ON);
    }

    @Test
    public void MRL_1289_UT_004_test_setAudioMode() {
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setAudioMode(AudioModeStateNotification.AUDIO_MODE_OFF);
        assertEquals(audioModeStateNotification.getAudioMode(),
                AudioModeStateNotification.AUDIO_MODE_OFF);
        assertFalse(audioModeStateNotification.getAudioMode()
                == AudioModeStateNotification.AUDIO_MODE_ON);
        audioModeStateNotification.setAudioMode(AudioModeStateNotification.AUDIO_MODE_ON);
        assertEquals(audioModeStateNotification.getAudioMode(),
                AudioModeStateNotification.AUDIO_MODE_ON);
        assertFalse(audioModeStateNotification.getAudioMode()
                == AudioModeStateNotification.AUDIO_MODE_OFF);
        audioModeStateNotification.setAudioMode(AudioModeStateNotification
                .AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT);
        assertEquals(audioModeStateNotification.getAudioMode(),
                AudioModeStateNotification.AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT);
        assertFalse(audioModeStateNotification.getAudioMode()
                == AudioModeStateNotification.AUDIO_MODE_OFF);
        assertFalse(audioModeStateNotification.getAudioMode()
                == AudioModeStateNotification.AUDIO_MODE_ON);

    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        assertEquals(audioModeStateNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION);
        assertFalse(audioModeStateNotification.getSubCmdValue()
                == VCpuCommands.SUBCMD_AUDIO_MODE_STATE_GETTING_REQUEST);
    }

    @Test
    public void MRL_1289_UT_006_test_createAudioModeStateNotification() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION;
        command.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioModeStateNotification.AUDIO_MODE_ON
        };

        new AudioModeStateNotification(command);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException{
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setSequenceNumber(AudioModeStateNotification.SEQUENCE_NUMBER_NOTIFICATION - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException {
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setAudioModeExceptionLowerBound()
            throws IllegalArgumentException{
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setAudioMode(AudioModeStateNotification.AUDIO_MODE_OFF - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setAudioModeExceptionUpperBound()
            throws IllegalArgumentException {
        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setAudioMode(AudioModeStateNotification
                .AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT + 1);
    }
}
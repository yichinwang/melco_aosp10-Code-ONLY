/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeManagerControlNotification.class})
public class AudioModeManagerControlNotificationTest {
    private final int IllegalArgumentLow = 0x00;
    private final int IllegalArgumentHigh = 0x03;

    @Test
    public void MRL_1289_UT_001_test_getAudioModeManagerInfo() {
        AudioModeManagerControlNotification audioModeManagerControlNotification =
                new AudioModeManagerControlNotification(
                        AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);
        assertEquals(audioModeManagerControlNotification.getAudioModeManagerInfo(),
                AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);
        assertFalse(audioModeManagerControlNotification.getAudioModeManagerInfo()
                == AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_STOP);
    }

    @Test
    public void MRL_1289_UT_002_test_setAudioModeManagerInfo() {
        AudioModeManagerControlNotification audioModeManagerControlNotification =
                new AudioModeManagerControlNotification(
                        AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);
        assertEquals(audioModeManagerControlNotification.getAudioModeManagerInfo(),
                AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);
        assertFalse(audioModeManagerControlNotification.getAudioModeManagerInfo()
                == AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_STOP);
        audioModeManagerControlNotification
                .setAudioModeManagerInfo(AudioModeManagerControlNotification
                        .AUDIO_MODE_MANAGER_STOP);
        assertEquals(audioModeManagerControlNotification.getAudioModeManagerInfo(),
                AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_STOP);
        assertFalse(audioModeManagerControlNotification.getAudioModeManagerInfo()
                == AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        AudioModeManagerControlNotification audioModeManagerControlNotification =
                new AudioModeManagerControlNotification(
                        AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);
        assertEquals(audioModeManagerControlNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_NOTIFICATION);
        assertFalse(audioModeManagerControlNotification.getSubCmdValue()
                == VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setAudioModeManagerInfoExceptionLowBound()
            throws IllegalArgumentException {
        AudioModeManagerControlNotification audioModeManagerControlNotification =
                new AudioModeManagerControlNotification(
                        AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);
        audioModeManagerControlNotification.setAudioModeManagerInfo(IllegalArgumentLow);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setAudioModeManagerInfoExceptionUpperBound()
            throws IllegalArgumentException {
        AudioModeManagerControlNotification audioModeManagerControlNotification =
                new AudioModeManagerControlNotification(
                        AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);
        audioModeManagerControlNotification.setAudioModeManagerInfo(IllegalArgumentHigh);
    }

    @Test
    public void MRL_2547_UT_003_test_AudioModeManagerControlNotificationException(){
        CpuCommand command = new CpuCommand();
        command.data = new byte[]{TestConstants.ILLEGAL_VALUE_1};
        AudioModeManagerControlNotification notification = new AudioModeManagerControlNotification(
                TestConstants.ILLEGAL_VALUE_1);
        Assert.assertTrue(notification.isInvalidCommand());
    }
}
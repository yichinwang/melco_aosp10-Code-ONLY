/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LastAudioInformationNotification.class})
public class LastAudioInformationNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getLastAudioInfo() {
        LastAudioInformationNotification lastAudioInformationNotification =
                new LastAudioInformationNotification();
        lastAudioInformationNotification.setLastAudioInfo(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO);
        assertEquals(lastAudioInformationNotification.getLastAudioInfo(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO);
    }

    @Test
    public void MRL_1289_UT_002_test_setLastAudioInfo() {
        LastAudioInformationNotification lastAudioInformationNotification =
                new LastAudioInformationNotification();
        lastAudioInformationNotification.setLastAudioInfo(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
        assertEquals(lastAudioInformationNotification.getLastAudioInfo(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);

    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        LastAudioInformationNotification lastAudioInformationNotification =
                new LastAudioInformationNotification();
        assertEquals(lastAudioInformationNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION);
    }

    @Test
    public void MRL_1289_UT_004_test_createLastAudioInformationNotification() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION;
        command.data = new byte[1];
        command.data[0] = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
        LastAudioInformationNotification lastAudioInformationNotification =
                new LastAudioInformationNotification(command);
        assertEquals(lastAudioInformationNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION);
    }
}
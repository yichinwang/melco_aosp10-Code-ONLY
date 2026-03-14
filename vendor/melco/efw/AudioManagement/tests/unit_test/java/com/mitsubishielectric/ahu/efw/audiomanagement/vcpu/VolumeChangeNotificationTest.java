/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeNotification
        .VOLUME_LEVEL_BOTTOM_RANGE;
import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeNotification
        .VOLUME_LEVEL_TOP_RANGE;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VolumeChangeNotification.class})
public class VolumeChangeNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getVolumeGroup() {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setVolumeGroup(VolumeChangeNotification.VOLUME_GROUP_NAVIGATION);
        assertEquals(volumeChangeNotification.getVolumeGroup(),
                VolumeChangeNotification.VOLUME_GROUP_NAVIGATION);
    }

    @Test
    public void MRL_1289_UT_002_test_setVolumeGroup() {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setVolumeGroup(VolumeChangeNotification.VOLUME_GROUP_ENTERTAINMENT);
        assertEquals(volumeChangeNotification.getVolumeGroup(),
                VolumeChangeNotification.VOLUME_GROUP_ENTERTAINMENT);
        volumeChangeNotification.setVolumeGroup(VolumeChangeNotification.VOLUME_GROUP_NAVIGATION);
        assertEquals(volumeChangeNotification.getVolumeGroup(),
                VolumeChangeNotification.VOLUME_GROUP_NAVIGATION);
        volumeChangeNotification.setVolumeGroup(VolumeChangeNotification.VOLUME_GROUP_TEL);
        assertEquals(volumeChangeNotification.getVolumeGroup(),
                VolumeChangeNotification.VOLUME_GROUP_TEL);
        volumeChangeNotification.setVolumeGroup(VolumeChangeNotification.VOLUME_GROUP_VR);
        assertEquals(volumeChangeNotification.getVolumeGroup(),
                VolumeChangeNotification.VOLUME_GROUP_VR);
        volumeChangeNotification.setVolumeGroup(VolumeChangeNotification.VOLUME_GROUP_RINGTONE);
        assertEquals(volumeChangeNotification.getVolumeGroup(),
                VolumeChangeNotification.VOLUME_GROUP_RINGTONE);
    }

    @Test
    public void MRL_1289_UT_003_test_getVolumeLevel() {
        final int TEST_VOLUME_LEVEL = 10;
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setVolumeLevel(TEST_VOLUME_LEVEL);
        assertEquals(volumeChangeNotification.getVolumeLevel(), TEST_VOLUME_LEVEL);
    }

    @Test
    public void MRL_1289_UT_004_test_setVolumeLevel() {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setVolumeLevel(volumeChangeNotification.VOLUME_LEVEL_BOTTOM_RANGE);
        assertEquals(volumeChangeNotification.getVolumeLevel(),
                volumeChangeNotification.VOLUME_LEVEL_BOTTOM_RANGE);
        volumeChangeNotification.setVolumeLevel(volumeChangeNotification.VOLUME_LEVEL_TOP_RANGE);
        assertEquals(volumeChangeNotification.getVolumeLevel(),
                volumeChangeNotification.VOLUME_LEVEL_TOP_RANGE);
    }

    @Test
    public void MRL_1289_UT_005_test_getReason() {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setReason(
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST);
        assertEquals(volumeChangeNotification.getReason(),
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST);
    }

    @Test
    public void MRL_1289_UT_006_test_setReason() {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setReason(
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION);
        assertEquals(volumeChangeNotification.getReason(),
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION);
        volumeChangeNotification.setReason(VolumeChangeNotification
                .VOLUME_CHANGE_REASON_BY_HW_KEY);
        assertEquals(volumeChangeNotification.getReason(),
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_HW_KEY);
        volumeChangeNotification.setReason(VolumeChangeNotification
                .VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST);
        assertEquals(volumeChangeNotification.getReason(),
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST);
    }

    @Test
    public void MRL_44916_UT_001_test_setKeySenseVolumeLimitStatus() {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setKeySenseVolumeLimitStatus(
                VolumeChangeNotification.KEYSENSE_VOLUME_LIMIT);
        assertEquals(VolumeChangeNotification.KEYSENSE_VOLUME_LIMIT,
                volumeChangeNotification.getKeySenseVolumeLimitStatus());

        volumeChangeNotification.setKeySenseVolumeLimitStatus(
                VolumeChangeNotification.KEYSENSE_VOLUME_NO_LIMIT);
        assertEquals(VolumeChangeNotification.KEYSENSE_VOLUME_NO_LIMIT,
                volumeChangeNotification.getKeySenseVolumeLimitStatus());
    }

    @Test
    public void MRL_1289_UT_007_test_getSubCmdValue() {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        assertEquals(volumeChangeNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION);
    }

    @Test
    public void MRL_1289_UT_008_test_createVolumeChangeNotification() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION;
        command.data = new byte[]{
                VolumeChangeNotification.VOLUME_GROUP_ENTERTAINMENT,
                AbstractVolumeGroupCommand.VOLUME_GROUP_ENTERTAINMENT,
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION,
                VolumeChangeNotification.KEYSENSE_VOLUME_NO_LIMIT
        };
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification(command);
        assertEquals(volumeChangeNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setVolumeGroupExceptionLowerBound()
            throws IllegalArgumentException{
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setVolumeGroup(VolumeChangeNotification
                .VOLUME_GROUP_ENTERTAINMENT - 1);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setVolumeGroupExceptionLowerBound()
            throws IllegalArgumentException{
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setVolumeGroup(VolumeChangeNotification.VOLUME_GROUP_RINGTONE + 1);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setVolumeLevelExceptionLowerBound()
            throws IllegalArgumentException {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setVolumeLevel(VOLUME_LEVEL_BOTTOM_RANGE - 1 );
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setVolumeLevelExceptionUpperBound()
            throws IllegalArgumentException {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setVolumeLevel(VOLUME_LEVEL_TOP_RANGE + 1 );
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_005_test_setReasonExceptionLowerBound()
            throws IllegalArgumentException {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setReason(
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST - 1);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_006_test_setReasonExceptionUpperBound()
            throws IllegalArgumentException {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setReason(
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION + 1);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_44916_UT_002_test_setKeySenseVolumeLimitStatusException()
            throws IllegalArgumentException {
        VolumeChangeNotification volumeChangeNotification = new VolumeChangeNotification();
        volumeChangeNotification.setKeySenseVolumeLimitStatus(
                VolumeChangeNotification.KEYSENSE_VOLUME_LIMIT + 1);
    }
}

/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VolumeControlRequest.class})
public class VolumeControlRequestTest {

    @Test
    public void MRL_1289_UT_001_test_getVolumeGroup() {
        VolumeControlRequest volumeControlRequest = new VolumeControlRequest(
                VolumeControlRequest.VOLUME_GROUP_ENTERTAINMENT, 0x07);
        assertEquals(volumeControlRequest.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_ENTERTAINMENT);
        volumeControlRequest.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_NAVIGATION);
        assertEquals(volumeControlRequest.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_NAVIGATION);
        volumeControlRequest.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_TEL);
        assertEquals(volumeControlRequest.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_TEL);
        volumeControlRequest.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_VR);
        assertEquals(volumeControlRequest.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_VR);
        volumeControlRequest.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_RINGTONE);
        assertEquals(volumeControlRequest.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_RINGTONE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setVolumeGroup() {
        VolumeControlRequest volumeControlRequest = new VolumeControlRequest(
                VolumeControlRequest.VOLUME_GROUP_ENTERTAINMENT, 0x07);
        volumeControlRequest.setVolumeGroup(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getVolumeLevel() {
        VolumeControlRequest volumeControlRequest = new VolumeControlRequest(
                VolumeControlRequest.VOLUME_GROUP_ENTERTAINMENT, 0x07);
        assertEquals(volumeControlRequest.getVolumeLevel(), 0x07);
    }

    @Test
    public void MRL_1289_UT_004_test_setVolumeLevel() {
        VolumeControlRequest volumeControlRequest = new VolumeControlRequest(
                VolumeControlRequest.VOLUME_GROUP_ENTERTAINMENT,
                VolumeControlRequest.VOLUME_LEVEL_BOTTOM_RANGE);
        assertEquals(volumeControlRequest.getVolumeLevel(),
                VolumeControlRequest.VOLUME_LEVEL_BOTTOM_RANGE);
        volumeControlRequest.setVolumeLevel(VolumeControlRequest.VOLUME_LEVEL_TOP_RANGE);
        assertEquals(volumeControlRequest.getVolumeLevel(),
                VolumeControlRequest.VOLUME_LEVEL_TOP_RANGE);
    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        VolumeControlRequest volumeControlRequest = new VolumeControlRequest(
                VolumeControlRequest.VOLUME_GROUP_ENTERTAINMENT, 0x07);
        assertEquals(volumeControlRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_VOLUME_CONTROL_REQUEST);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setVolumeLevelExceptionLowerBound()
            throws IllegalArgumentException{
        VolumeControlRequest volumeControlRequest = new VolumeControlRequest(
                VolumeControlRequest.VOLUME_GROUP_ENTERTAINMENT,
                VolumeControlRequest.VOLUME_LEVEL_BOTTOM_RANGE);
        volumeControlRequest.setVolumeLevel(VolumeControlRequest.VOLUME_LEVEL_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setVolumeLevelExceptionUpperBound()
            throws IllegalArgumentException{
        VolumeControlRequest volumeControlRequest = new VolumeControlRequest(
                VolumeControlRequest.VOLUME_GROUP_ENTERTAINMENT,
                VolumeControlRequest.VOLUME_LEVEL_TOP_RANGE);
        volumeControlRequest.setVolumeLevel(VolumeControlRequest.VOLUME_LEVEL_TOP_RANGE + 1);
    }
}
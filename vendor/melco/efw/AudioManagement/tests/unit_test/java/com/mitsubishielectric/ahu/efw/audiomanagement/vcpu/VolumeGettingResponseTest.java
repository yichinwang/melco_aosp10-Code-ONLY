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
@PrepareForTest({VolumeGettingResponse.class})
public class VolumeGettingResponseTest {

    @Test
    public void MRL_1289_UT_001_test_getVolumeLevelEntertainment() {
        final int TEST_VOLUME_LEVEL = 2;
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeLevelEntertainment(TEST_VOLUME_LEVEL);
        assertEquals(volumeGettingResponse.getVolumeLevelEntertainment(), TEST_VOLUME_LEVEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setVolumeLevelEntertainment() {
        final int TEST_VOLUME_LEVEL = 2;
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeLevelEntertainment(TEST_VOLUME_LEVEL);
        assertEquals(volumeGettingResponse.getVolumeLevelEntertainment(), TEST_VOLUME_LEVEL);
        volumeGettingResponse.setVolumeLevelEntertainment(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_003_test_getVolumeLevelNavi() {
        final int TEST_VOLUME_LEVEL = 2;
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeLevelNavi(TEST_VOLUME_LEVEL);
        assertEquals(volumeGettingResponse.getVolumeLevelNavi(), TEST_VOLUME_LEVEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_004_test_setVolumeLevelNavi() {
        final int TEST_VOLUME_LEVEL = 2;
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeLevelNavi(TEST_VOLUME_LEVEL);
        assertEquals(volumeGettingResponse.getVolumeLevelNavi(), TEST_VOLUME_LEVEL);
        volumeGettingResponse.setVolumeLevelNavi(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_005_test_getVolumeLevelTel() {
        final int TEST_VOLUME_LEVEL = 2;
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeLevelTel(TEST_VOLUME_LEVEL);
        assertEquals(volumeGettingResponse.getVolumeLevelTel(), TEST_VOLUME_LEVEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_006_test_setVolumeLevelTel() {
        final int TEST_VOLUME_LEVEL = 2;
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeLevelTel(TEST_VOLUME_LEVEL);
        assertEquals(volumeGettingResponse.getVolumeLevelTel(), TEST_VOLUME_LEVEL);
        volumeGettingResponse.setVolumeLevelTel(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_007_test_getVolumeLevelVR() {
        final int TEST_VOLUME_LEVEL = 2;
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeLevelVR(TEST_VOLUME_LEVEL);
        assertEquals(volumeGettingResponse.getVolumeLevelVR(), TEST_VOLUME_LEVEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_008_test_setVolumeLevelVR() {
        final int TEST_VOLUME_LEVEL = 2;
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeLevelVR(TEST_VOLUME_LEVEL);
        assertEquals(volumeGettingResponse.getVolumeLevelVR(), TEST_VOLUME_LEVEL);
        volumeGettingResponse.setVolumeLevelVR(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_009_test_getCurrentVolumeGroup() {
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeGroup(
                VolumeGettingResponse.VOLUME_GROUP_ENTERTAINMENT);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeGettingResponse.VOLUME_GROUP_ENTERTAINMENT);
        volumeGettingResponse.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_NAVIGATION);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_NAVIGATION);
        volumeGettingResponse.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_TEL);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_TEL);
        volumeGettingResponse.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_VR);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_VR);
        volumeGettingResponse.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_RINGTONE);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_RINGTONE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_010_test_setCurrentVolumeGroup() {
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        volumeGettingResponse.setVolumeGroup(VolumeGettingResponse.VOLUME_GROUP_NAVIGATION);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeGettingResponse.VOLUME_GROUP_NAVIGATION);
        volumeGettingResponse.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_NAVIGATION);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_NAVIGATION);
        volumeGettingResponse.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_TEL);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_TEL);
        volumeGettingResponse.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_VR);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_VR);
        volumeGettingResponse.setVolumeGroup(VolumeControlRequest.VOLUME_GROUP_RINGTONE);
        assertEquals(volumeGettingResponse.getVolumeGroup(),
                VolumeControlRequest.VOLUME_GROUP_RINGTONE);
        volumeGettingResponse.setVolumeGroup(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_011_test_getSubCmdValue() {
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse();
        assertEquals(volumeGettingResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE);
    }

    @Test
    public void MRL_1289_UT_012_test_createVolumeGettingResponse() {
        final int TEST_VOLUME_LEVEL_ENTERTAINMENT = 5;
        final int TEST_VOLUME_LEVEL_NAVI = 0;
        final int TEST_VOLUME_LEVEL_TEL = 5;
        final int TEST_VOLUME_LEVEL_VR = 10;
        final int TEST_VOLUME_LEVEL_RINGTONE = 20;
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE;
        command.data = new byte[]{
                TEST_VOLUME_LEVEL_ENTERTAINMENT,
                TEST_VOLUME_LEVEL_NAVI,
                TEST_VOLUME_LEVEL_TEL,
                TEST_VOLUME_LEVEL_VR,
                TEST_VOLUME_LEVEL_RINGTONE,
                VolumeGettingResponse.VOLUME_GROUP_ENTERTAINMENT
        };
        VolumeGettingResponse volumeGettingResponse = new VolumeGettingResponse(command);
        assertEquals(TEST_VOLUME_LEVEL_ENTERTAINMENT, volumeGettingResponse.getVolumeLevelEntertainment());
        assertEquals(TEST_VOLUME_LEVEL_NAVI, volumeGettingResponse.getVolumeLevelNavi());
        assertEquals(TEST_VOLUME_LEVEL_TEL, volumeGettingResponse.getVolumeLevelTel());
        assertEquals(TEST_VOLUME_LEVEL_VR, volumeGettingResponse.getVolumeLevelVR());
        assertEquals(TEST_VOLUME_LEVEL_RINGTONE, volumeGettingResponse.getVolumeLevelRingtone());
        assertEquals(volumeGettingResponse.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setVolumeLevelRingtoneException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelRingtone(VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setVolumeLevelRingtoneException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelRingtone(VolumeGettingResponse.VOLUME_LEVEL_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setVolumeLevelVRException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelVR(VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setVolumeLevelVRException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelVR(VolumeGettingResponse.VOLUME_LEVEL_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_005_test_setVolumeLevelTelException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelTel(VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_006_test_setVolumeLevelTelException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelTel(VolumeGettingResponse.VOLUME_LEVEL_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_007_test_setVolumeLevelNaviException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelNavi(VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_008_test_setVolumeLevelNaviException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelNavi(VolumeGettingResponse.VOLUME_LEVEL_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_009_test_setVolumeLevelEntertainmentException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelEntertainment(VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_010_test_setVolumeLevelEntertainmentException()
            throws IllegalArgumentException{
        VolumeGettingResponse instance = new VolumeGettingResponse();
        instance.setVolumeLevelEntertainment(VolumeGettingResponse.VOLUME_LEVEL_TOP_RANGE + 1);
    }
}
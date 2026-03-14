/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.reflection.Whitebox;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({InfoControl.class})
public class InfoControlTest {

    @Test
    public void MRL_1289_UT_001_test_getDriverFrontInterrupt() {
        InfoControl infoControl = new InfoControl();
        infoControl.setDriverFrontInterrupt(InfoControl.INTERRUPT_NO_CHANGE);
        assertEquals(infoControl.getDriverFrontInterrupt(), InfoControl.INTERRUPT_NO_CHANGE);
    }

    @Test
    public void MRL_1289_UT_002_test_getPassengerFrontInterrupt() {
        InfoControl infoControl = new InfoControl();
        infoControl.setPassengerFrontInterrupt(InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(infoControl.getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
    }

    @Test
    public void MRL_1289_UT_003_test_getDriverRearInterrupt() {
        InfoControl infoControl = new InfoControl();
        infoControl.setDriverRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(infoControl.getDriverRearInterrupt(), InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
    }

    @Test
    public void MRL_1289_UT_004_test_getPassengerRearInterrupt() {
        InfoControl infoControl = new InfoControl();
        infoControl.setPassengerRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(infoControl.getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
    }

    @Test
    public void MRL_1289_UT_005_test_getCanAmpOut() {
        InfoControl infoControl = new InfoControl();
        infoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT);
        assertEquals(infoControl.getCanAmpOut(), InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT);
    }

    @Test
    public void MRL_1289_UT_006_test_getPriorityType() {
        InfoControl infoControl = new InfoControl();
        infoControl.setPriorityType(InfoControl.PRIORITY_TYPE_ECALL);
        assertEquals(infoControl.getPriorityType(), InfoControl.PRIORITY_TYPE_ECALL);
    }

    @Test
    public void MRL_1289_UT_007_test_getAudioSourceId() {
        InfoControl infoControl = new InfoControl();
        infoControl.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
        assertEquals(infoControl.getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_008_test_setDriverFrontInterrupt() {
        InfoControl infoControl = new InfoControl();
        infoControl.setDriverFrontInterrupt(InfoControl.INTERRUPT_NO_CHANGE);
        assertEquals(infoControl.getDriverFrontInterrupt(), InfoControl.INTERRUPT_NO_CHANGE);
        infoControl.setDriverFrontInterrupt(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_009_test_setPassengerFrontInterrupt() {
        InfoControl infoControl = new InfoControl();
        infoControl.setPassengerFrontInterrupt(InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(infoControl.getPassengerFrontInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        infoControl.setPassengerFrontInterrupt(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_010_test_setDriverRearInterrupt() {
        InfoControl infoControl = new InfoControl();
        infoControl.setDriverRearInterrupt(InfoControl.INTERRUPT_NO_CHANGE);
        assertEquals(infoControl.getDriverRearInterrupt(), InfoControl.INTERRUPT_NO_CHANGE);
        infoControl.setDriverRearInterrupt(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_011_test_setPassengerRearInterrupt() {
        InfoControl infoControl = new InfoControl();
        infoControl.setPassengerRearInterrupt(InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        assertEquals(infoControl.getPassengerRearInterrupt(),
                InfoControl.INTERRUPT_SOUND_IS_OUTPUT);
        infoControl.setPassengerRearInterrupt(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_012_test_setCanAmpOut() {
        InfoControl infoControl = new InfoControl();
        infoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT);
        assertEquals(infoControl.getCanAmpOut(), InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT);
        infoControl.setCanAmpOut(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_013_test_setPriorityType() {
        InfoControl infoControl = new InfoControl();
        infoControl.setPriorityType(InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(infoControl.getPriorityType(), InfoControl.PRIORITY_TYPE_ENTERTAINMENT);
        infoControl.setPriorityType(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_1289_UT_014_test_setAudioSourceId() {
        InfoControl infoControl = new InfoControl();
        infoControl.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
        assertEquals(infoControl.getAudioSourceId(),
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
    }

    @Test
    public void MRL_1289_UT_015_test_createInfoControl() {
        new InfoControl(0b01010101, InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT,
                InfoControl.PRIORITY_TYPE_ECALL, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                InfoControl.VOLUME_GROUP_TEL);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setVolumeGroupException() {
        InfoControl infoControl = new InfoControl(0b01010101,
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT, InfoControl.PRIORITY_TYPE_ECALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, InfoControl.VOLUME_GROUP_TEL);
        infoControl.setVolumeGroup(TestConstants.ILLEGAL_VALUE_1);
    }
    @Test
    public void MRL_2547_UT_002_test_outputCANToChar(){
        InfoControl infoControl = new InfoControl(0b01010101,
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT, InfoControl.PRIORITY_TYPE_ECALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, InfoControl.VOLUME_GROUP_TEL);
        assertTrue(infoControl.toString().contains("CAN:MUTE "));
        infoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT);
        assertTrue(infoControl.toString().contains("CAN:ENT  "));

        infoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1);
        assertTrue(infoControl.toString().contains("CAN:INFO1"));

        infoControl.setCanAmpOut(InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2);
        assertTrue(infoControl.toString().contains("CAN:INFO2"));

        Whitebox.setInternalState(infoControl, "mCanAmpOut",
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2 + 1);
        assertTrue(infoControl.toString().contains("CAN:?    "));
    }

    @Test
    public void MRL_2547_UT_003_test_interruptOutToChar(){
        InfoControl infoControl = new InfoControl(0b00000000,
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT, InfoControl.PRIORITY_TYPE_ECALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, InfoControl.VOLUME_GROUP_TEL);
        assertTrue(infoControl.toString().contains("MMMM"));

        infoControl = new InfoControl(0b01010101,
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT, InfoControl.PRIORITY_TYPE_ECALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, InfoControl.VOLUME_GROUP_TEL);
        assertTrue(infoControl.toString().contains("UUUU"));

        infoControl = new InfoControl(0b11111111,
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT, InfoControl.PRIORITY_TYPE_ECALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, InfoControl.VOLUME_GROUP_TEL);
        assertTrue(infoControl.toString().contains("----"));

        Whitebox.setInternalState(infoControl, "mDriverFrontInterrupt", 0b10);
        Whitebox.setInternalState(infoControl, "mPassengerFrontInterrupt", 0b10);
        Whitebox.setInternalState(infoControl, "mDriverRearInterrupt", 0b10);
        Whitebox.setInternalState(infoControl, "mPassengerRearInterrupt", 0b10);
        assertTrue(infoControl.toString().contains("????"));
    }

    @Test
    public void MRL_2547_UT_004_test_setVolumeGroup(){
        InfoControl infoControl = new InfoControl(0b01010101,
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT, InfoControl.PRIORITY_TYPE_ECALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                InfoControl.VOLUME_GROUP_ENTERTAINMENT);
        assertTrue(infoControl.toString().contains(" VG:" +
                InfoControl.VOLUME_GROUP_ENTERTAINMENT));
        infoControl.setVolumeGroup(InfoControl.VOLUME_GROUP_NAVIGATION);
        assertTrue(infoControl.toString().contains(" VG:" +
                InfoControl.VOLUME_GROUP_NAVIGATION));
        infoControl.setVolumeGroup(InfoControl.VOLUME_GROUP_TEL);
        assertTrue(infoControl.toString().contains(" VG:" +
                InfoControl.VOLUME_GROUP_TEL));
        infoControl.setVolumeGroup(InfoControl.VOLUME_GROUP_VR);
        assertTrue(infoControl.toString().contains(" VG:" +
                InfoControl.VOLUME_GROUP_VR));
        infoControl.setVolumeGroup(InfoControl.VOLUME_GROUP_RINGTONE);
        assertTrue(infoControl.toString().contains(" VG:" +
                InfoControl.VOLUME_GROUP_RINGTONE));
    }
}

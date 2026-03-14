/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MuteStateChangeNotification.class})
public class RingtoneMuteControlRequestTest {

    @Test
    public void MRL_2566_UT_001_test_getRingtoneMuteState() {
        RingtoneMuteControlRequest ringtoneMuteControlRequest = new RingtoneMuteControlRequest(
                RingtoneMuteControlRequest.MUTE_STATE_OFF);
        assertEquals(ringtoneMuteControlRequest.getRingtoneMuteState(),
                RingtoneMuteControlRequest.MUTE_STATE_OFF);
    }

    @Test (expected = IllegalArgumentException.class)
    public void MRL_2566_UT_002_test_setRingtoneMuteState() {
        RingtoneMuteControlRequest ringtoneMuteControlRequest = new RingtoneMuteControlRequest(
                RingtoneMuteControlRequest.MUTE_STATE_OFF);
        ringtoneMuteControlRequest.setRingtoneMuteState(RingtoneMuteControlRequest.MUTE_STATE_ON);
        assertEquals(ringtoneMuteControlRequest.getRingtoneMuteState(),
                RingtoneMuteControlRequest.MUTE_STATE_ON);
        ringtoneMuteControlRequest.setRingtoneMuteState(0x02);
    }

    @Test
    public void MRL_2566_UT_003_test_getSubCmdValue() {
        RingtoneMuteControlRequest ringtoneMuteControlRequest = new RingtoneMuteControlRequest(
                RingtoneMuteControlRequest.MUTE_STATE_OFF);
        assertEquals(ringtoneMuteControlRequest.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_CONTROL_REQUEST);
    }
}
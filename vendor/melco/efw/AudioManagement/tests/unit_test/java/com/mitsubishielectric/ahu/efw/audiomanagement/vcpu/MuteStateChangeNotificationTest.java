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
public class MuteStateChangeNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getMuteState() {
        MuteStateChangeNotification muteStateChangeNotification = new MuteStateChangeNotification();
        muteStateChangeNotification.setMuteState(MuteControlRequest.MUTE_STATE_ON);
        assertEquals(muteStateChangeNotification.getMuteState(), MuteControlRequest.MUTE_STATE_ON);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_1289_UT_002_test_setMuteState() {
        MuteStateChangeNotification muteStateChangeNotification = new MuteStateChangeNotification();
        muteStateChangeNotification.setMuteState(MuteControlRequest.MUTE_STATE_OFF);
        assertEquals(muteStateChangeNotification.getMuteState(), MuteControlRequest.MUTE_STATE_OFF);
        muteStateChangeNotification.setMuteState(0x05);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        MuteStateChangeNotification muteStateChangeNotification = new MuteStateChangeNotification();
        assertEquals(muteStateChangeNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION);
    }
}
/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({CanMuteChangeNotification.class})
public class CanMuteChangeNotificationTest {
    private final int IllegalArgumentMuteSignalLow = CanMuteChangeNotification.MUTE_STATE_OFF - 1;
    private final int IllegalArgumentMuteSignalHigh = CanMuteChangeNotification.MUTE_STATE_ON + 1;
    private final int IllegalArgumentSignalTypeLow =
            CanMuteChangeNotification.CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE - 5;
    private final int IllegalArgumentSignalTypeHigh = CanMuteChangeNotification
            .CAN_SIGNAL_TYPE_REVERSE_MUTE + 5;

    @Test
    public void MRL_1289_UT_001_test_getCanSignalType() {
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setCanSignalType(
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE);
        assertEquals(canMuteChangeNotification.getCanSignalType(),
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE);
    }

    @Test
    public void MRL_1289_UT_002_test_setCanSignalType() {
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setCanSignalType(
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_KEY_SENSE_ENTERTAINMENT_MUTE);
        assertEquals(canMuteChangeNotification.getCanSignalType(),
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_KEY_SENSE_ENTERTAINMENT_MUTE);
        canMuteChangeNotification.setCanSignalType(
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE);
        assertEquals(canMuteChangeNotification.getCanSignalType(),
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE);
    }

    @Test
    public void MRL_1289_UT_003_test_getMuteStatus() {
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setMuteStatus(CanMuteChangeNotification.MUTE_STATE_ON);
        assertEquals(canMuteChangeNotification.getMuteStatus(),
                CanMuteChangeNotification.MUTE_STATE_ON);
    }

    @Test
    public void MRL_1289_UT_004_test_setMuteStatus() {
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setMuteStatus(CanMuteChangeNotification.MUTE_STATE_ON);
        assertEquals(canMuteChangeNotification.getMuteStatus(),
                CanMuteChangeNotification.MUTE_STATE_ON);
        canMuteChangeNotification.setMuteStatus(CanMuteChangeNotification.MUTE_STATE_OFF);
        assertEquals(canMuteChangeNotification.getMuteStatus(),
                CanMuteChangeNotification.MUTE_STATE_OFF);
    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        assertEquals(canMuteChangeNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION);
    }

    @Test
    public void MRL_1289_UT_006_test_createCanMuteChangeNotification() {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION;
        command.data = new byte[]{
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_KEY_SENSE_ENTERTAINMENT_MUTE,
                CanMuteChangeNotification.MUTE_STATE_ON
        };
        new CanMuteChangeNotification(command);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setMuteStatusExceptionLowerBound()
            throws IllegalArgumentException{
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setMuteStatus(IllegalArgumentMuteSignalLow);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setMuteStatusExceptionUpperBound()
            throws IllegalArgumentException{
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setMuteStatus(IllegalArgumentMuteSignalHigh);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setMuteStatusExceptionLowerBound()
            throws IllegalArgumentException{
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setCanSignalType(IllegalArgumentSignalTypeLow);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setMuteStatusExceptionUpperBound()
            throws IllegalArgumentException{
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setCanSignalType(IllegalArgumentSignalTypeHigh);
    }

    @Test
    public void MRL_56127_UT_UT_001_test_createCanMuteChangeNotification() {
        CanMuteChangeNotification canMuteChangeNotification = new CanMuteChangeNotification();
        canMuteChangeNotification.setCanSignalType(
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE);
        assertEquals(CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE,
                canMuteChangeNotification.getCanSignalType());
    }

}
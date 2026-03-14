package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffDoorMode;
import org.junit.Test;

public class SwitchDoorCommandTest {
    @Test
    public void createCommand() {
        SwitchDoorCommand command = new SwitchDoorCommand(ESwitchOffDoorMode.OFF);
        assertEquals(command.cmd, 0x85);
        assertEquals(command.subCmd, 0x8F);
        assertEquals(command.data[0], 2);
        assertEquals(command.data[1], 0);
    }

    @Test
    public void checkSwitchDoorOff() {
        SwitchDoorCommand command = new SwitchDoorCommand(ESwitchOffDoorMode.OFF);
        assertEquals(command.data[2], 0);
    }

    @Test
    public void checkSwitchDoorOn() {
        SwitchDoorCommand command = new SwitchDoorCommand(ESwitchOffDoorMode.ON);
        assertEquals(command.data[2], 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkIllegal() {
        SwitchDoorCommand command = new SwitchDoorCommand(ESwitchOffDoorMode.UNKNOWN);
    }
}

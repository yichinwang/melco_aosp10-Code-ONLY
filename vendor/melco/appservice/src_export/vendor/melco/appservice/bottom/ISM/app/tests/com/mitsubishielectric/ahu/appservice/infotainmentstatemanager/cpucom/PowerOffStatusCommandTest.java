package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;
import org.junit.Test;

public class PowerOffStatusCommandTest {
    @Test
    public void commandCreateTest() {
        PowerOffStatusCommand uut = new PowerOffStatusCommand(EPowerOffState.NOT_POWER_OFF);
        assertEquals(5, uut.data[0]);
        assertEquals(0, uut.data[1]);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x8F, uut.subCmd);
    }

    @Test
    public void checkNotOffTest() {
        PowerOffStatusCommand uut = new PowerOffStatusCommand(EPowerOffState.NOT_POWER_OFF);
        assertEquals(0, uut.data[2]);
    }

    @Test
    public void checkOffTest() {
        PowerOffStatusCommand uut = new PowerOffStatusCommand(EPowerOffState.POWEROFF);
        assertEquals(1, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void illegalStateTest() {
        PowerOffStatusCommand uut = new PowerOffStatusCommand(EPowerOffState.UNKNOWN);
    }
}

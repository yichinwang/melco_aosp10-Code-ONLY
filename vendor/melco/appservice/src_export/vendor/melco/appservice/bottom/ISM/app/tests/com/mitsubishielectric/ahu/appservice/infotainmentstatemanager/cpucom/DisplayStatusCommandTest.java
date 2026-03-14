package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class DisplayStatusCommandTest {
    private static final byte DISPLAY_OFF = 0;
    private static final byte DISPLAY_NORMAL = 2;
    private static final byte TYPE = 7;

    @Test
    public void createCommand() {
        DisplayStatusCommand command = new DisplayStatusCommand(false);
        assertEquals(command.cmd, 0x85);
        assertEquals(command.subCmd, 0x8F);
        assertEquals(command.data[0], TYPE);
        assertEquals(command.data[1], 0);
    }

    @Test
    public void blackScreenIsOn() {
        DisplayStatusCommand command = new DisplayStatusCommand(false);
        assertEquals(command.data[2], DISPLAY_NORMAL);
    }

    @Test
    public void blackScreenIsOff() {
        DisplayStatusCommand command = new DisplayStatusCommand(true);
        assertEquals(command.data[2], DISPLAY_OFF);
    }
}

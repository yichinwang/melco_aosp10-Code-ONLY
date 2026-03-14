package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESelfRebootState;
import org.junit.Test;

public class SelfRebootCommandTest {
    @Test
    public void createCommand() {
        SelfRebootCommand command = new SelfRebootCommand(ESelfRebootState.SELF_REBOOT_NOT_NEEDED);
        assertEquals(command.cmd, 0x85);
        assertEquals(command.subCmd, 0x8F);
        assertEquals(command.data[0], 10);
        assertEquals(command.data[1], 0);
    }

    @Test
    public void checkRebootNotNeeded() {
        SelfRebootCommand command = new SelfRebootCommand(ESelfRebootState.SELF_REBOOT_NOT_NEEDED);
        assertEquals(command.data[2], 0);
    }

    @Test
    public void checkRebootNeeded() {
        SelfRebootCommand command = new SelfRebootCommand(ESelfRebootState.SELF_REBOOT_NEEDED);
        assertEquals(command.data[2], 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkIllegal() {
        SelfRebootCommand command = new SelfRebootCommand(ESelfRebootState.UNKNOWN);
    }
}

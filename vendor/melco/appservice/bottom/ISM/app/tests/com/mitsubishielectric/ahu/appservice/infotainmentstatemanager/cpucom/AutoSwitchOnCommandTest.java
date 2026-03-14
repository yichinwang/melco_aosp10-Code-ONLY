package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;
import org.junit.Test;

public class AutoSwitchOnCommandTest {
    @Test
    public void createCommand() {
        AutoSwitchOnCommand command = new AutoSwitchOnCommand(EAutoSwitchOnMode.RECALL_LAST);
        assertEquals(command.cmd, 0x85);
        assertEquals(command.subCmd, 0x8F);
        assertEquals(command.data[0], 3);
        assertEquals(command.data[1], 0);
    }

    @Test
    public void checkRecallLast() {
        AutoSwitchOnCommand command = new AutoSwitchOnCommand(EAutoSwitchOnMode.RECALL_LAST);
        assertEquals(command.data[2], 0);
    }

    @Test
    public void checkNotActive() {
        AutoSwitchOnCommand command = new AutoSwitchOnCommand(EAutoSwitchOnMode.NOT_ACTIVE);
        assertEquals(command.data[2], 1);
    }

    @Test
    public void checkActive() {
        AutoSwitchOnCommand command = new AutoSwitchOnCommand(EAutoSwitchOnMode.ACTIVE);
        assertEquals(command.data[2], 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkIllegal() {
        AutoSwitchOnCommand command = new AutoSwitchOnCommand(EAutoSwitchOnMode.UNKNOWN);
    }
}

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffTimeout;
import org.junit.Test;

public class SwitchOffTimeoutCommandTest {
    private static int MAX_TIMEOUT_VALUE = 65534;
    private static int MIN_TIMEOUT_VALUE = 0;

    @Test
    public void createCommand() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(ESwitchOffTimeout.MIN00);
        assertEquals(command.cmd, 0x85);
        assertEquals(command.subCmd, 0x8F);
        assertEquals(command.data[0], 4);
    }

    @Test
    public void createCommandFromInt() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(10);
        assertEquals(command.cmd, 0x85);
        assertEquals(command.subCmd, 0x8F);
        assertEquals(command.data[0], 4);
    }

    @Test
    public void checkMin00() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(ESwitchOffTimeout.MIN00);
        assertEquals(command.data[1], 0);
        assertEquals(command.data[2], 0);
    }

    @Test
    public void checkMin20() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(ESwitchOffTimeout.MIN20);
        short fromBytesData = (short) ((command.data[1] & 0xFF) << 8 | (command.data[2] & 0xFF));
        assertEquals(fromBytesData, 1200);
    }

    @Test
    public void checkMin60() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(ESwitchOffTimeout.MIN60);
        short fromBytesData = (short) ((command.data[1] & 0xFF) << 8 | (command.data[2] & 0xFF));
        assertEquals(fromBytesData, 3600);
    }

    @Test
    public void checkMin180() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(ESwitchOffTimeout.MIN180);
        short fromBytesData = (short) ((command.data[1] & 0xFF) << 8 | (command.data[2] & 0xFF));
        assertEquals(fromBytesData, 10800);
    }

    @Test
    public void checkZeroIntValue() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(0);
        int fromBytesData = (int) ((command.data[1] & 0xFF) << 8 | (command.data[2] & 0xFF));
        assertEquals(fromBytesData, 0);
    }

    @Test
    public void checkMaxRangeIntValue() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(MAX_TIMEOUT_VALUE);
        int fromBytesData = (int) ((command.data[1] & 0xFF) << 8 | (command.data[2] & 0xFF));
        assertEquals(fromBytesData, MAX_TIMEOUT_VALUE);
    }

    @Test
    public void checkRandomInt() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(3333);
        int fromBytesData = (int) ((command.data[1] & 0xFF) << 8 | (command.data[2] & 0xFF));
        assertEquals(fromBytesData, 3333);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkIllegal() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(ESwitchOffTimeout.UNKNOWN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkIllegalWithIntValue() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(MAX_TIMEOUT_VALUE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkIllegalWithMinValue() {
        SwitchOffTimeoutCommand command = new SwitchOffTimeoutCommand(MIN_TIMEOUT_VALUE - 1);
    }
}

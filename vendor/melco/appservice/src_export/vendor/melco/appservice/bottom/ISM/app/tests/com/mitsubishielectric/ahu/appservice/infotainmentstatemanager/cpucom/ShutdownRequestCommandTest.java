package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import org.junit.Test;

public class ShutdownRequestCommandTest {
    @Test
    public void createCommandTest() {
        ShutdownRequestCommand uut = new ShutdownRequestCommand(true);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x17, uut.subCmd);
        assertNotNull(uut.data);
        assertEquals(1, uut.data.length);
    }

    @Test
    public void commandWithOnTest() {
        ShutdownRequestCommand uut = new ShutdownRequestCommand(true);
        assertEquals(0x1, uut.data[0]);
    }

    @Test
    public void commandWithOffTest() {
        ShutdownRequestCommand uut = new ShutdownRequestCommand(false);
        assertEquals(0x0, uut.data[0]);
    }
}

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import org.junit.Test;

public class LcdErrorBacklightRequestCommandTest {
    @Test
    public void LcdErrorBacklightRequestCommandConstructorTest() {
        LcdErrorBacklightRequestCommand uut = new LcdErrorBacklightRequestCommand();
        assertEquals(0x85, uut.cmd);
        assertEquals(0x03, uut.subCmd);
        assertNotNull(uut.data);
        assertEquals(2, uut.data.length);
        assertEquals(0x01, uut.data[0]);
        assertEquals(0x03, uut.data[1]);
    }
}

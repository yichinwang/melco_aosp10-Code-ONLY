package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import org.junit.Test;

public class MainHuStatusRequestCommandTest {
    @Test
    public void commandCreateTest() {
        MainHuStatusRequestCommand uut = new MainHuStatusRequestCommand();
        assertEquals(0x85, uut.cmd);
        assertEquals(0x06, uut.subCmd);
    }
}

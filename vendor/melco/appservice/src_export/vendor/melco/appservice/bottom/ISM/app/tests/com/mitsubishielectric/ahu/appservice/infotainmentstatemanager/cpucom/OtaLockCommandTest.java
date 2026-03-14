package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class OtaLockCommandTest {
    @Test
    public void commandCreateTest() {
        OtaLockCommand uut = new OtaLockCommand(EOtaLockState.OFF);
        assertEquals(12, uut.data[0]);
        assertEquals(0, uut.data[1]);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x8F, uut.subCmd);
    }

    @Test
    public void checkOtaLockOnTest() {
        OtaLockCommand uut = new OtaLockCommand(EOtaLockState.ON);
        assertEquals(1, uut.data[2]);
    }

    @Test
    public void checkOtaLockOffTest() {
        OtaLockCommand uut = new OtaLockCommand(EOtaLockState.OFF);
        assertEquals(0, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkOtaLockNullTest() {
        new OtaLockCommand(null);
    }
}

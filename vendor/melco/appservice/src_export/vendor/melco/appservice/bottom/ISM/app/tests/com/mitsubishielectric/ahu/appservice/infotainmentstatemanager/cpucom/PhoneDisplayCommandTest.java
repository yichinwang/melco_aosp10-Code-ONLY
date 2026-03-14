package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import org.junit.Test;

public class PhoneDisplayCommandTest {
    @Test
    public void commandCreateTest() {
        PhoneDisplayCommand uut = new PhoneDisplayCommand(EPhoneDisplayState.SHOW);
        assertEquals(6, uut.data[0]);
        assertEquals(0, uut.data[1]);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x8F, uut.subCmd);
    }

    @Test
    public void checkShowTest() {
        PhoneDisplayCommand uut = new PhoneDisplayCommand(EPhoneDisplayState.SHOW);
        assertEquals(1, uut.data[2]);
    }

    @Test
    public void checkHideTest() {
        PhoneDisplayCommand uut = new PhoneDisplayCommand(EPhoneDisplayState.HIDE);
        assertEquals(0, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void illegalStateTest() {
        PhoneDisplayCommand uut = new PhoneDisplayCommand(EPhoneDisplayState.UNKNOWN);
    }
}

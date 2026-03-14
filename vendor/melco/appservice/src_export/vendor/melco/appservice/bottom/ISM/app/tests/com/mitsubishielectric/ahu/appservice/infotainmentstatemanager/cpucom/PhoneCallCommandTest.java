package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import org.junit.Test;

public class PhoneCallCommandTest {
    @Test
    public void commandCreateTest() {
        PhoneCallCommand uut = new PhoneCallCommand(EPhoneCallState.ACTIVE);
        assertEquals(1, uut.data[0]);
        assertEquals(0, uut.data[1]);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x10, uut.subCmd);
    }

    @Test
    public void checkShowTest() {
        PhoneCallCommand uut = new PhoneCallCommand(EPhoneCallState.ACTIVE);
        assertEquals(1, uut.data[2]);
    }

    @Test
    public void checkHideTest() {
        PhoneCallCommand uut = new PhoneCallCommand(EPhoneCallState.NOT_ACTIVE);
        assertEquals(0, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void illegalStateTest() {
        PhoneCallCommand uut = new PhoneCallCommand(EPhoneCallState.UNKNOWN);
    }
}

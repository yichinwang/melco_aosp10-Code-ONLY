package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ACallCommandTest {
    private static final byte A_CALL_OFF = 0;
    private static final byte A_CALL_ON = 1;
    private static final byte A_CALL_STATE_MESSAGE_TYPE = 3;

    @Test
    public void commandCreateTest() {
        ACallCommand uut = new ACallCommand(EACallStatus.OFF);
        assertEquals(A_CALL_STATE_MESSAGE_TYPE, uut.data[0]);
        assertEquals(0, uut.data[1]);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x10, uut.subCmd);
    }

    @Test
    public void checkACallOnTest() {
        ACallCommand uut = new ACallCommand(EACallStatus.ON);
        assertEquals(A_CALL_ON, uut.data[2]);
    }

    @Test
    public void checkACallOffTest() {
        ACallCommand uut = new ACallCommand(EACallStatus.OFF);
        assertEquals(A_CALL_OFF, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkACallNullTest() {
        new ACallCommand(null);
    }
}

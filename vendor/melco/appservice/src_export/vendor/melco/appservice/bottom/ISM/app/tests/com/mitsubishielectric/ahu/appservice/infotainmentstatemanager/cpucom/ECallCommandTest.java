package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ECallCommandTest {
    private static final byte E_CALL_OFF = 0;
    private static final byte E_CALL_LEGISLATIVE_ON = 1;
    private static final byte E_CALL_ON = 2;
    private static final byte E_CALL_STATE_MESSAGE_TYPE = 2;

    @Test
    public void commandCreateTest() {
        ECallCommand uut = new ECallCommand(EECallStatus.OFF);
        assertEquals(E_CALL_STATE_MESSAGE_TYPE, uut.data[0]);
        assertEquals(0, uut.data[1]);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x10, uut.subCmd);
    }

    @Test
    public void checkECallLegislativeOnTest() {
        ECallCommand uut = new ECallCommand(EECallStatus.LEGISLATIVE_ON);
        assertEquals(E_CALL_LEGISLATIVE_ON, uut.data[2]);
    }

    @Test
    public void checkECallPrivateOnTest() {
        ECallCommand uut = new ECallCommand(EECallStatus.PRIVATE_ON);
        assertEquals(E_CALL_ON, uut.data[2]);
    }

    @Test
    public void checkECallOffTest() {
        ECallCommand uut = new ECallCommand(EECallStatus.OFF);
        assertEquals(E_CALL_OFF, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkECallNullTest() {
        new ECallCommand(null);
    }
}

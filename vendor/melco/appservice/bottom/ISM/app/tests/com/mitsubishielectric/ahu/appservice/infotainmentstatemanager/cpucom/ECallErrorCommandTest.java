package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ECallErrorCommandTest {
    private static final byte E_CALL_ERROR_OFF = 0;
    private static final byte E_CALL_ERROR_ON = 1;
    private static final byte E_CALL_ERROR_STATE_MESSAGE_TYPE = 14;

    @Test
    public void commandCreateTest() {
        ECallErrorCommand uut = new ECallErrorCommand(EECallErrorStatus.OFF);
        assertEquals(E_CALL_ERROR_STATE_MESSAGE_TYPE, uut.data[0]);
        assertEquals(0, uut.data[1]);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x8F, uut.subCmd);
    }

    @Test
    public void eCallErrorOffTest() {
        ECallErrorCommand uut = new ECallErrorCommand(EECallErrorStatus.OFF);
        assertEquals(E_CALL_ERROR_OFF, uut.data[2]);
    }

    @Test
    public void eCallErrorOnTest() {
        ECallErrorCommand uut = new ECallErrorCommand(EECallErrorStatus.ON);
        assertEquals(E_CALL_ERROR_ON, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void eCallErrorNullTest() {
        new ECallErrorCommand(null);
    }
}

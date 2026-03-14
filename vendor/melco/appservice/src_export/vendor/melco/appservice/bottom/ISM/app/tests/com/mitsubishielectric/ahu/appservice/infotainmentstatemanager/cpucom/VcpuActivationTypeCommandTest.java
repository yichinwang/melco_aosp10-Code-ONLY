package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class VcpuActivationTypeCommandTest {
    private static final byte ENG_MODE_ID = 7;
    private static final int ENG_MODE_REQUEST_CMD = 0xD3;
    private static final int ENG_MODE_REQUEST_SUBCMD = 0x01;

    @Test
    public void commandCreateTest() {
        VcpuActivationTypeCommand uut = new VcpuActivationTypeCommand();
        assertEquals(0, uut.data[0]);
        assertEquals(ENG_MODE_ID, uut.data[1]);
        assertEquals(ENG_MODE_REQUEST_CMD, uut.cmd);
        assertEquals(ENG_MODE_REQUEST_SUBCMD, uut.subCmd);
    }
}

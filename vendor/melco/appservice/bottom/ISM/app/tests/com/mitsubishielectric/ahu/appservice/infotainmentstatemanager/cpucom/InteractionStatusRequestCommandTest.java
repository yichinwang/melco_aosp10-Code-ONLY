package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class InteractionStatusRequestCommandTest {
    private static final int INTERACTION_STATUS_REQUEST_CMD = 0x85;
    private static final int INTERACTION_STATUS_REQUEST_SUBCMD = 0x00;

    @Test
    public void commandCreateTest() {
        InteractionStatusRequestCommand uut = new InteractionStatusRequestCommand();
        assertEquals(INTERACTION_STATUS_REQUEST_CMD, uut.cmd);
        assertEquals(INTERACTION_STATUS_REQUEST_SUBCMD, uut.subCmd);
    }
}

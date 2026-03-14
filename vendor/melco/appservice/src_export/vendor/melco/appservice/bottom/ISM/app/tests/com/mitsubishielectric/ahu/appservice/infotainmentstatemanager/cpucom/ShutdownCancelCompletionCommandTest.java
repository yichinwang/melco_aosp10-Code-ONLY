/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ShutdownCancelCompletionCommandTest {
    private static final int STARTUP_SHUTDOWN_DATA_FORMAT_CMD = 0x71;
    private static final int SHUTDOWN_CANCEL_COMPLETION_SUBCMD = 0x0D;

    @Test
    public void commandCreationTest() {
        ShutdownCancelCompletionCommand uut = new ShutdownCancelCompletionCommand();
        assertEquals(STARTUP_SHUTDOWN_DATA_FORMAT_CMD, uut.cmd);
        assertEquals(SHUTDOWN_CANCEL_COMPLETION_SUBCMD, uut.subCmd);
    }
}

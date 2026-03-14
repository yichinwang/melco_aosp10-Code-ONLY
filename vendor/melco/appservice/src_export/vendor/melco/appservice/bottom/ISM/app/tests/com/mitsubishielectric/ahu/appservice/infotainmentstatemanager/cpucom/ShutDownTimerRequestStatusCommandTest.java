/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import org.junit.Test;

public class ShutDownTimerRequestStatusCommandTest {
    @Test
    public void createCommandTest() {
        ShutDownTimerRequestStatusCommand uut =
                new ShutDownTimerRequestStatusCommand(EShutDownTimerRequest.WAIT_REQUIRED);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x8F, uut.subCmd);
        assertNotNull(uut.data);
        assertEquals(0, uut.data[1]);
        assertEquals(0x10, uut.data[0]);
    }

    @Test
    public void commandWithPendingTest() {
        ShutDownTimerRequestStatusCommand uut =
                new ShutDownTimerRequestStatusCommand(EShutDownTimerRequest.WAIT_REQUIRED);
        assertEquals(0x1, uut.data[2]);
    }

    @Test
    public void commandWithInactiveTest() {
        ShutDownTimerRequestStatusCommand uut =
                new ShutDownTimerRequestStatusCommand(EShutDownTimerRequest.NO_WAIT);
        assertEquals(0x0, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void commandWithNullTest() {
        new ShutDownTimerRequestStatusCommand(null);
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class DoorStatusGetRequestCommandTest {
    private static final int DOOR_STATUS_GET_REQUEST_CMD = 0xF9;
    private static final int DOOR_STATUS_GET_REQUEST_SUBCMD = 0x0C;

    @Test
    public void commandCreateTest() {
        final DoorStatusGetRequestCommand command = new DoorStatusGetRequestCommand();
        assertEquals(DOOR_STATUS_GET_REQUEST_CMD, command.cmd);
        assertEquals(DOOR_STATUS_GET_REQUEST_SUBCMD, command.subCmd);
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class MotaUpdateCommandTest {
    private static final int SYSTEM_STATUS_INFO_CMD = 0x85;
    private static final int MAIN_STATUS_CHANGE_NOTIFICATION_SUBCMD = 0x8F;
    private static final int MOTA_UPDATE_MSG_TYPE = 0x12;

    @Test
    public void commandCreationTest() {
        MotaUpdateCommand uut = new MotaUpdateCommand(EMotaUpdateStatus.AVAILABLE);
        assertEquals(SYSTEM_STATUS_INFO_CMD, uut.cmd);
        assertEquals(MAIN_STATUS_CHANGE_NOTIFICATION_SUBCMD, uut.subCmd);
        assertEquals(MOTA_UPDATE_MSG_TYPE, uut.data[0]);
        assertEquals(0, uut.data[1]);
    }

    @Test
    public void commandAvailableTest() {
        MotaUpdateCommand uut = new MotaUpdateCommand(EMotaUpdateStatus.AVAILABLE);
        assertEquals(1, uut.data[2]);
    }

    @Test
    public void commandNotAvailableTest() {
        MotaUpdateCommand uut = new MotaUpdateCommand(EMotaUpdateStatus.NOT_AVAILABLE);
        assertEquals(0, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void commandNullTest() {
        new MotaUpdateCommand(null);
    }
}

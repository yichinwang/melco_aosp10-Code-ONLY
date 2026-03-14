/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class TbmFotaUpdateCommandTest {
    private static final int SYSTEM_STATUS_INFO_CMD = 0x85;
    private static final int MAIN_STATUS_CHANGE_NOTIFICATION_SUBCMD = 0x8F;
    private static final int TBM_FOTA_UPDATE_MSG_TYPE = 0x14;

    @Test
    public void commandCreationTest() {
        TbmFotaUpdateCommand uut = new TbmFotaUpdateCommand(ETbmFotaUpdateStatus.AVAILABLE);
        assertEquals(SYSTEM_STATUS_INFO_CMD, uut.cmd);
        assertEquals(MAIN_STATUS_CHANGE_NOTIFICATION_SUBCMD, uut.subCmd);
        assertEquals(TBM_FOTA_UPDATE_MSG_TYPE, uut.data[0]);
        assertEquals(0, uut.data[1]);
    }

    @Test
    public void commandAvailableTest() {
        TbmFotaUpdateCommand uut = new TbmFotaUpdateCommand(ETbmFotaUpdateStatus.AVAILABLE);
        assertEquals(1, uut.data[2]);
    }

    @Test
    public void commandNotAvailableTest() {
        TbmFotaUpdateCommand uut = new TbmFotaUpdateCommand(ETbmFotaUpdateStatus.NOT_AVAILABLE);
        assertEquals(0, uut.data[2]);
    }

    @Test
    public void commandAvailableUserOff() {
        TbmFotaUpdateCommand uut =
                new TbmFotaUpdateCommand(ETbmFotaUpdateStatus.AVAILABLE_USER_OFF);
        assertEquals(2, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void commandNullTest() {
        new TbmFotaUpdateCommand(null);
    }
}

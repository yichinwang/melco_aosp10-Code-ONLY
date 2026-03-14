/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UsbMapUpdateCommandTest {
    private static final int SYSTEM_STATUS_INFO_CMD = 0x85;
    private static final int MAIN_STATUS_CHANGE_NOTIFICATION_SUBCMD = 0x8F;
    private static final int USB_MAP_UPDATE_MSG_TYPE = 0x13;

    @Test
    public void commandCreationTest() {
        UsbMapUpdateCommand uut = new UsbMapUpdateCommand(EUsbMapUpdate.AVAILABLE);
        assertEquals(SYSTEM_STATUS_INFO_CMD, uut.cmd);
        assertEquals(MAIN_STATUS_CHANGE_NOTIFICATION_SUBCMD, uut.subCmd);
        assertEquals(USB_MAP_UPDATE_MSG_TYPE, uut.data[0]);
        assertEquals(0, uut.data[1]);
    }

    @Test
    public void commandAvailableTest() {
        UsbMapUpdateCommand uut = new UsbMapUpdateCommand(EUsbMapUpdate.AVAILABLE);
        assertEquals(1, uut.data[2]);
    }

    @Test
    public void commandNotAvailableTest() {
        UsbMapUpdateCommand uut = new UsbMapUpdateCommand(EUsbMapUpdate.NOT_AVAILABLE);
        assertEquals(0, uut.data[2]);
    }

    @Test
    public void commandAvailableUserOff() {
        UsbMapUpdateCommand uut = new UsbMapUpdateCommand(EUsbMapUpdate.AVAILABLE_USER_OFF);
        assertEquals(2, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void commandNullTest() {
        UsbMapUpdateCommand uut = new UsbMapUpdateCommand(null);
    }
}

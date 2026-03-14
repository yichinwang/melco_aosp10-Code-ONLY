/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import org.junit.Test;

public class SecondAppPopupStatusCommandTest {
    @Test
    public void createCommandTest() {
        SecondAppPopupStatusCommand uut =
                new SecondAppPopupStatusCommand(ESecondAppPopupStatus.DISPLAY);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x8F, uut.subCmd);
        assertNotNull(uut.data);
        assertEquals(0, uut.data[1]);
        assertEquals(0xF, uut.data[0]);
    }

    @Test
    public void commandWithDisplayTest() {
        SecondAppPopupStatusCommand uut =
                new SecondAppPopupStatusCommand(ESecondAppPopupStatus.DISPLAY);
        assertEquals(0x2, uut.data[2]);
    }

    @Test
    public void commandWithPendingTest() {
        SecondAppPopupStatusCommand uut =
                new SecondAppPopupStatusCommand(ESecondAppPopupStatus.PENDING);
        assertEquals(0x1, uut.data[2]);
    }

    @Test
    public void commandWithInactiveTest() {
        SecondAppPopupStatusCommand uut =
                new SecondAppPopupStatusCommand(ESecondAppPopupStatus.INACTIVE);
        assertEquals(0x0, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void commandNullTest() {
        new SecondAppPopupStatusCommand(null);
    }
}

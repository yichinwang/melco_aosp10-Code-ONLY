/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import org.junit.Test;

public class HvacPopupStatusCommandTest {
    private static final byte HIDE = 0;
    private static final byte SHOW = 1;
    private static final byte highByte = 0;
    private static final byte dataType = 0xb;
    private static final int cmd = 0x85;
    private static final int subcmd = 0x8f;

    @Test
    public void createCommandWithShowStatus() {
        CpuCommand command = new HvacPopupStatusCommand(EHvacPopupStatus.SHOW);
        assertEquals(cmd, command.cmd);
        assertEquals(subcmd, command.subCmd);
        assertEquals(dataType, command.data[0]);
        assertEquals(highByte, command.data[1]);
        assertEquals(SHOW, command.data[2]);
    }

    @Test
    public void createCommandWithHideStatus() {
        CpuCommand command = new HvacPopupStatusCommand(EHvacPopupStatus.HIDE);
        assertEquals(cmd, command.cmd);
        assertEquals(subcmd, command.subCmd);
        assertEquals(dataType, command.data[0]);
        assertEquals(highByte, command.data[1]);
        assertEquals(HIDE, command.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createCommandWithNullStatus() {
        new HvacPopupStatusCommand(null);
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import junit.framework.Assert;
import org.junit.Test;

public class TbmFotaPopupCommandTest {
    private final int cmd = 0x85;
    private final int subcmd = 0x8f;
    private final byte dataType = 0x15;
    private final byte highDataByte = 0;
    private final byte hide = 0;
    private final byte show = 1;

    @Test
    public void createCommandWithStatusHide() {
        CpuCommand testCommand = new TbmFotaPopupCommand(ETbmFotaPopupStatus.HIDE);
        Assert.assertEquals(testCommand.cmd, cmd);
        Assert.assertEquals(testCommand.subCmd, subcmd);
        Assert.assertEquals(testCommand.data[0], dataType);
        Assert.assertEquals(testCommand.data[1], highDataByte);
        Assert.assertEquals(testCommand.data[2], hide);
    }

    @Test
    public void createCommandWithStatusShow() {
        CpuCommand testCommand = new TbmFotaPopupCommand(ETbmFotaPopupStatus.SHOW);
        Assert.assertEquals(testCommand.cmd, cmd);
        Assert.assertEquals(testCommand.subCmd, subcmd);
        Assert.assertEquals(testCommand.data[0], dataType);
        Assert.assertEquals(testCommand.data[1], highDataByte);
        Assert.assertEquals(testCommand.data[2], show);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createCommandWithStatusNull() {
        new TbmFotaPopupCommand(null);
    }
}

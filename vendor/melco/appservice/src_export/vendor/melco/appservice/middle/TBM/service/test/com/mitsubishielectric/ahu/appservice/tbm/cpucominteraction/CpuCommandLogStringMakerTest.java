/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CpuCommandLogStringMakerTest {

    private CpuCommand buildCmd(int cmd, int dataQuantity) {
        if (dataQuantity == 0) {
            return new CpuCommand(cmd, cmd, null);
        }
        byte [] data = new byte[dataQuantity];
        for (int i = 0; i < dataQuantity; ++i) {
          data[i] = 1;
        }
        return new CpuCommand(cmd, cmd, data);
    }

    @Test
    public void getCommandAndDataNull() {
        CpuCommand testCommand = buildCmd(0,0);
        String result = testCommand.toString() + "[]";
        Assert.assertEquals(CpuCommandLogStringMaker.cpuCommandToLogString(testCommand), result);
    }

    @Test
    public void getCommandNullDataNotNull() {
        CpuCommand testCommand = buildCmd(0, 1);
        String result = testCommand.toString() + "[01]";
        Assert.assertEquals(CpuCommandLogStringMaker.cpuCommandToLogString(testCommand), result);
    }

    @Test
    public void getCommandNullArg2() {
        CpuCommand testCommand = buildCmd(1, 0);
        String result = testCommand.toString() + "[]";
        Assert.assertEquals(CpuCommandLogStringMaker.cpuCommandToLogString(testCommand), result);
    }

    @Test
    public void getCommandOneData() {
        CpuCommand testCommand = buildCmd(1, 1);
        String result = testCommand.toString() + "[01]";
        Assert.assertEquals(CpuCommandLogStringMaker.cpuCommandToLogString(testCommand), result);
    }

    @Test
    public void GetCommandTwoData() {
        CpuCommand testCommand = buildCmd(1, 2);
        String result = testCommand.toString() + "[01,01]";
        Assert.assertEquals(CpuCommandLogStringMaker.cpuCommandToLogString(testCommand), result);
    }

    @Test
    public void testLogUsualTbmCommand() {
        CpuCommand testCommand = new CpuCommand(0x40, 0x81, null);
        String result = testCommand.toString() + "[]";
        Assert.assertEquals(CpuCommandLogStringMaker.cpuCommandToLogString(testCommand), result);
    }

    @Test
    public void testLogTbmCommandWithLocationData() {
        byte[] data = new byte[] {
                0, 1, 0, 0, 0, 10, 20, 30, 88, 49, 82, 60, 0, 10, 20, 30, 88, 49,
                82, 60, 0, 0, 0, 0, 0, 0, 0, 0, 0 ,0, 0, 0, 0
        };
        CpuCommand testCommand = new CpuCommand(0x40, 0x82, data);
        String expectedDataRepresentation = "[00,01,00,00,00,XX,XX,XX,XX,XX,XX,XX,XX,XX,XX,XX"
                + ",XX,XX,XX,XX,XX,00,00,00,00,00,00,00,00,00,00,00,00]";
        String result = testCommand.toString() + expectedDataRepresentation;
        Assert.assertEquals(CpuCommandLogStringMaker.cpuCommandToLogString(testCommand), result);
    }
}

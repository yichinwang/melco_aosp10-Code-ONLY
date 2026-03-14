/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class CommandValidatorTest {

    private final List<CmdValidatorConstants.CommandId> mCommands;
    private final CommandValidator mValidator;

    private final int cmd = 0x40;
    private final int sub = 0x89;
    private final int length = 2;

    public CommandValidatorTest() {
        mCommands = new ArrayList<>();
        mCommands.add(CmdValidatorConstants.CommandId.TBM_FD_1_HI);

        mValidator = new CommandValidator(mCommands);
    }

    @Test
    public void validateWithNullCommand() {
        assertFalse(mValidator.validate(null));
    }

    @Test
    public void validateInvalidCommand() {
        assertFalse(mValidator.validate(new CpuCommand(0x00, sub, new byte[length])));
    }

    @Test
    public void validateInvalidSub() {
        assertFalse(mValidator.validate(new CpuCommand(cmd, 0x00, new byte[length])));
    }

    @Test
    public void validateWithNullCommandData() {
        assertFalse(mValidator.validate(new CpuCommand(cmd, sub, null)));
    }

    @Test
    public void validateWithInvalidDataLength() {
        assertFalse(mValidator.validate(new CpuCommand(cmd, sub, new byte[length + 1])));
    }

    @Test
    public void validateValidCommand() {
        assertTrue(mValidator.validate(new CpuCommand(cmd, sub, new byte[length])));
    }

}
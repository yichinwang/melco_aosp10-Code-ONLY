/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * Used to perform sanity check on V-Cpu command.
 */
public interface ICpuCommandValidator {
    /**
     * Call to perform V-Cpu command validation
     * @param command V-Cpu command to validate, CpuCommand
     * @return true if given command is valid, false otherwise
     */
    boolean validate(CpuCommand command);
}

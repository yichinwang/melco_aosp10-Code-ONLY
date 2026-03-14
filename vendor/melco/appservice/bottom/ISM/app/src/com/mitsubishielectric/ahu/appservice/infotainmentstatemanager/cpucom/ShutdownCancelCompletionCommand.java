/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * This class represents the inter-CPU command from MCPU to VCPU, which informs VCPU about Shutdown
 * Cancel Completion (the inter-CPU command 0x710D).
 */
public class ShutdownCancelCompletionCommand extends CpuCommand {
    private static final int STARTUP_SHUTDOWN_DATA_FORMAT_CMD = 0x71;
    private static final int SHUTDOWN_CANCEL_COMPLETION_SUBCMD = 0x0D;

    public ShutdownCancelCompletionCommand() {
        cmd = STARTUP_SHUTDOWN_DATA_FORMAT_CMD;
        subCmd = SHUTDOWN_CANCEL_COMPLETION_SUBCMD;
    }
}

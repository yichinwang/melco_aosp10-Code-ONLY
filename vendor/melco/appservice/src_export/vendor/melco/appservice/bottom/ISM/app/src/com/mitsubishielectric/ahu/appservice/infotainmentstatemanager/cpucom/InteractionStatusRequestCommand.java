/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/** This class is used to create interaction status request command to V-CPU */
public class InteractionStatusRequestCommand extends CpuCommand {
    private static final int INTERACTION_STATUS_REQUEST_CMD = 0x85;
    private static final int INTERACTION_STATUS_REQUEST_SUBCMD = 0x00;

    public InteractionStatusRequestCommand() {
        cmd = INTERACTION_STATUS_REQUEST_CMD;
        subCmd = INTERACTION_STATUS_REQUEST_SUBCMD;
    }
}

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/** This class is used to create Engineering Mode request command to V-CPU */
public class EngineeringModeRequestCommand extends CpuCommand {
    private static final int ENG_MODE_REQUEST_CMD = 0xD3;
    private static final int ENG_MODE_REQUEST_SUBCMD = 0x01;

    public EngineeringModeRequestCommand() {
        cmd = ENG_MODE_REQUEST_CMD;
        subCmd = ENG_MODE_REQUEST_SUBCMD;
    }
}

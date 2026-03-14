/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/** This is a concrete class to create Door Status Get Request CpuCommand */
public final class DoorStatusGetRequestCommand extends CpuCommand {
    private static final int DOOR_STATUS_GET_REQUEST_CMD = 0xF9;
    private static final int DOOR_STATUS_GET_REQUEST_SUBCMD = 0x0C;

    public DoorStatusGetRequestCommand() {
        cmd = DOOR_STATUS_GET_REQUEST_CMD;
        subCmd = DOOR_STATUS_GET_REQUEST_SUBCMD;
    }
}

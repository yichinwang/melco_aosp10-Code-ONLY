/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public class MainHuStatusRequestCommand extends CpuCommand {
    private static final int MAIN_HU_STATUS_REQUEST_CMD = 0x85;
    private static final int MAIN_HU_STATUS_REQUEST_SUBCMD = 0x06;

    public MainHuStatusRequestCommand() {
        cmd = MAIN_HU_STATUS_REQUEST_CMD;
        subCmd = MAIN_HU_STATUS_REQUEST_SUBCMD;
    }
}

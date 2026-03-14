package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/** This is a basic class to create Main Status change request commands to V-Cpu */
public class MainStatusRequestCommand extends CpuCommand {
    private static final int SYSTEM_SETTINGS_INFO_CMD = 0x85;
    private static final int MAIN_STATUS_REQUEST_SUBCMD = 0x10;

    public MainStatusRequestCommand() {
        cmd = SYSTEM_SETTINGS_INFO_CMD;
        subCmd = MAIN_STATUS_REQUEST_SUBCMD;
    }
}

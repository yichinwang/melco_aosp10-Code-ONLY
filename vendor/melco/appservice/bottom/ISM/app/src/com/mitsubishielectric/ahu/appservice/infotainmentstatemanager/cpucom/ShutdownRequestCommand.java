package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public class ShutdownRequestCommand extends CpuCommand {
    private static final int SYSTEM_SETTINGS_INFO_CMD = 0x85;
    private static final int SHUTDOWN_REQUEST_SUBCMD = 0x17;
    private static final byte ON = 0x01;
    private static final byte OFF = 0x00;

    public ShutdownRequestCommand(boolean isOn) {
        cmd = SYSTEM_SETTINGS_INFO_CMD;
        subCmd = SHUTDOWN_REQUEST_SUBCMD;
        data = new byte[1];
        data[0] = isOn ? ON : OFF;
    }
}

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public class BacklightControlRequestCommand extends CpuCommand {
    private static final int SYSTEM_SETTINGS_INFO_CMD = 0x85;
    private static final int BACKLIGHT_CONTROL_REQUEST_SUBCMD = 0x03;

    public BacklightControlRequestCommand() {
        cmd = SYSTEM_SETTINGS_INFO_CMD;
        subCmd = BACKLIGHT_CONTROL_REQUEST_SUBCMD;
    }
}

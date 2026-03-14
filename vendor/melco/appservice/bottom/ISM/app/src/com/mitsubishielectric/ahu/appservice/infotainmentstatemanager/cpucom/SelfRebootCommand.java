package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESelfRebootState;

/** This is a concrete class to create self reboot status changed CpuCommand */
public class SelfRebootCommand extends MainStatusNotificationCommand {
    private static final byte SELF_REBOOT_OFF = 0;
    private static final byte SELF_REBOOT_ON = 1;
    private static final byte TYPE = 10;

    public SelfRebootCommand(ESelfRebootState selfRebootState) {
        data = new byte[3];
        data[0] = TYPE;
        data[1] = 0;
        switch (selfRebootState) {
            case SELF_REBOOT_NOT_NEEDED:
                data[2] = SELF_REBOOT_OFF;
                break;
            case SELF_REBOOT_NEEDED:
                data[2] = SELF_REBOOT_ON;
                break;
            default:
                throw new IllegalArgumentException("Illegal self reboot state: " + selfRebootState);
        }
    }
}

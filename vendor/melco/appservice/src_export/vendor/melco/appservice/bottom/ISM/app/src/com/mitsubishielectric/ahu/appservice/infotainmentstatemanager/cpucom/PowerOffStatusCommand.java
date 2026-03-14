/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;

/** This is a concrete class to create "System Power Off" Popup result CpuCommand */
public class PowerOffStatusCommand extends MainStatusNotificationCommand {
    private static final byte NOT_POWER_OFF = 0;
    private static final byte POWER_OFF = 1;
    private static final byte POWER_OFF_POPUP_INFO_TYPE = 5;

    public PowerOffStatusCommand(EPowerOffState powerOffState) {
        data = new byte[3];
        data[0] = POWER_OFF_POPUP_INFO_TYPE;
        data[1] = 0;
        switch (powerOffState) {
            case NOT_POWER_OFF:
                data[2] = NOT_POWER_OFF;
                break;
            case POWEROFF:
                data[2] = POWER_OFF;
                break;
            default:
                throw new IllegalArgumentException("Illegal power off state: " + powerOffState);
        }
    }
}

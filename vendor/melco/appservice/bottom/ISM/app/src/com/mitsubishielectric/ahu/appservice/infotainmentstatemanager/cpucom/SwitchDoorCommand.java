package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffDoorMode;

/** This is a concrete class to create switch door status changed CpuCommand */
public class SwitchDoorCommand extends MainStatusNotificationCommand {
    private static final byte SWITCH_DOOR_OFF = 0;
    private static final byte SWITCH_DOOR_ON = 1;
    private static final byte TYPE = 2;

    public SwitchDoorCommand(ESwitchOffDoorMode switchOffDoorMode) {
        data = new byte[3];
        data[0] = TYPE;
        data[1] = 0;
        switch (switchOffDoorMode) {
            case OFF:
                data[2] = SWITCH_DOOR_OFF;
                break;
            case ON:
                data[2] = SWITCH_DOOR_ON;
                break;
            default:
                throw new IllegalArgumentException(
                        "Illegal switch door state: " + switchOffDoorMode);
        }
    }
}

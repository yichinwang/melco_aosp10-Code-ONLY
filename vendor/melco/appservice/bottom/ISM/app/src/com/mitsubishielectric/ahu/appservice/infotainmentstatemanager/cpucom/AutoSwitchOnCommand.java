package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;

/** This is a concrete class to create auto switch on status changed CpuCommand */
public class AutoSwitchOnCommand extends MainStatusNotificationCommand {
    private static final byte RECALL_LAST = 0;
    private static final byte NOT_ACTIVE = 1;
    private static final byte ACTIVE = 2;
    private static final byte TYPE = 3;

    public AutoSwitchOnCommand(EAutoSwitchOnMode autoSwitchOnMode) {
        data = new byte[3];
        data[0] = TYPE;
        data[1] = 0;
        switch (autoSwitchOnMode) {
            case RECALL_LAST:
                data[2] = RECALL_LAST;
                break;
            case NOT_ACTIVE:
                data[2] = NOT_ACTIVE;
                break;
            case ACTIVE:
                data[2] = ACTIVE;
                break;
            default:
                throw new IllegalArgumentException(
                        "Illegal auto switch on status: " + autoSwitchOnMode);
        }
    }
}

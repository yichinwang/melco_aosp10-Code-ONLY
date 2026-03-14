package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;

/** This is a concrete class to create Phone Display status changed CpuCommand */
public class PhoneDisplayCommand extends MainStatusNotificationCommand {
    private static final byte HIDE = 0;
    private static final byte SHOW = 1;
    private static final byte PHONE_DISPLAY_MESSAGE_TYPE = 6;

    public PhoneDisplayCommand(EPhoneDisplayState phoneDisplayState) {
        data = new byte[3];
        data[0] = PHONE_DISPLAY_MESSAGE_TYPE;
        data[1] = 0;
        switch (phoneDisplayState) {
            case HIDE:
                data[2] = HIDE;
                break;
            case SHOW:
                data[2] = SHOW;
                break;
            default:
                throw new IllegalArgumentException(
                        "Illegal phone display state: " + phoneDisplayState);
        }
    }
}

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;

/** This is a concrete class to create Phone Call status changed CpuCommand */
public class PhoneCallCommand extends MainStatusRequestCommand {
    private static final byte NOT_ACTIVE = 0;
    private static final byte ACTIVE = 1;
    private static final byte PHONE_CALL_INFO_TYPE = 1;

    public PhoneCallCommand(EPhoneCallState phoneCallState) {
        data = new byte[3];
        data[0] = PHONE_CALL_INFO_TYPE;
        data[1] = 0;
        switch (phoneCallState) {
            case NOT_ACTIVE:
                data[2] = NOT_ACTIVE;
                break;
            case ACTIVE:
                data[2] = ACTIVE;
                break;
            default:
                throw new IllegalArgumentException("Illegal phone call state: " + phoneCallState);
        }
    }
}

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;

/** This is a concrete class to create fota update status changed CpuCommand */
public class FotaUpdateCommand extends MainStatusNotificationCommand {
    private static final byte UNAVAILABLE = 0;
    private static final byte AVAILABLE = 1;
    private static final byte FINISHED = 2;
    private static final byte AVAILABLE_USER_OFF = 3;
    private static final byte FOTA_UPDATE_STATE_MESSAGE_TYPE = 1;

    public FotaUpdateCommand(EFotaUpdateState fotaUpdateState) {
        data = new byte[3];
        data[0] = FOTA_UPDATE_STATE_MESSAGE_TYPE;
        data[1] = 0;

        switch (fotaUpdateState) {
            case NOT_AVAILABLE:
                data[2] = UNAVAILABLE;
                break;
            case AVAILABLE:
                data[2] = AVAILABLE;
                break;
            case FINISHED:
                data[2] = FINISHED;
                break;
            case AVAILABLE_USER_OFF:
                data[2] = AVAILABLE_USER_OFF;
                break;
            default:
                throw new IllegalArgumentException("Illegal fota update state: " + fotaUpdateState);
        }
    }
}

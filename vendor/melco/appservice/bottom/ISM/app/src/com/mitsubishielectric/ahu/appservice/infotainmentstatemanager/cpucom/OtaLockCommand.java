/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;

/** This is a concrete class to create ota lock status changed CpuCommand */
public class OtaLockCommand extends MainStatusNotificationCommand {
    private static final byte OTA_UNLOCK = 0;
    private static final byte OTA_LOCK = 1;
    private static final byte OTA_LOCK_STATE_MESSAGE_TYPE = 12;

    public OtaLockCommand(EOtaLockState otaLockState) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = OTA_LOCK_STATE_MESSAGE_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;

        if (otaLockState == EOtaLockState.OFF) {
            data[DATA_LOW_BYTE_INDEX] = OTA_UNLOCK;
        } else if (otaLockState == EOtaLockState.ON) {
            data[DATA_LOW_BYTE_INDEX] = OTA_LOCK;
        } else {
            throw new IllegalArgumentException("Illegal ota lock state");
        }
    }
}

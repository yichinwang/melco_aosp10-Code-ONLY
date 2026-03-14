/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;

/** This is a concrete class to create E-Call Error status changed CpuCommand */
public class ECallErrorCommand extends MainStatusNotificationCommand {
    private static final byte E_CALL_ERROR_OFF = 0;
    private static final byte E_CALL_ERROR_ON = 1;
    private static final byte E_CALL_ERROR_STATE_MESSAGE_TYPE = 14;

    public ECallErrorCommand(EECallErrorStatus eCallErrorStatus) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = E_CALL_ERROR_STATE_MESSAGE_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;

        if (eCallErrorStatus == EECallErrorStatus.OFF) {
            data[DATA_LOW_BYTE_INDEX] = E_CALL_ERROR_OFF;
        } else if (eCallErrorStatus == EECallErrorStatus.ON) {
            data[DATA_LOW_BYTE_INDEX] = E_CALL_ERROR_ON;
        } else {
            throw new IllegalArgumentException("Illegal E-Call Error status");
        }
    }
}

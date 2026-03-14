/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;

/** This is a concrete class to create E-Call status changed CpuCommand */
public class ECallCommand extends MainStatusRequestCommand {
    private static final byte E_CALL_OFF = 0;
    private static final byte E_CALL_NOT_USED = 1;
    private static final byte E_CALL_ON = 2;
    private static final byte E_CALL_STATE_MESSAGE_TYPE = 2;

    public ECallCommand(EECallStatus eCallStatus) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = E_CALL_STATE_MESSAGE_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;

        if (eCallStatus == EECallStatus.OFF) {
            data[DATA_LOW_BYTE_INDEX] = E_CALL_OFF;
        } else if (eCallStatus == EECallStatus.LEGISLATIVE_ON) {
            data[DATA_LOW_BYTE_INDEX] = E_CALL_NOT_USED;
        } else if (eCallStatus == EECallStatus.PRIVATE_ON) {
            data[DATA_LOW_BYTE_INDEX] = E_CALL_ON;
        } else {
            throw new IllegalArgumentException("Illegal E-Call status");
        }
    }
}

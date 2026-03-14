/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;

/** This is a concrete class to create A-Call status changed CpuCommand */
public class ACallCommand extends MainStatusRequestCommand {
    private static final byte A_CALL_OFF = 0;
    private static final byte A_CALL_ON = 1;
    private static final byte A_CALL_STATE_MESSAGE_TYPE = 3;

    public ACallCommand(EACallStatus eCallStatus) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = A_CALL_STATE_MESSAGE_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;

        if (eCallStatus == EACallStatus.OFF) {
            data[DATA_LOW_BYTE_INDEX] = A_CALL_OFF;
        } else if (eCallStatus == EACallStatus.ON) {
            data[DATA_LOW_BYTE_INDEX] = A_CALL_ON;
        } else {
            throw new IllegalArgumentException("Illegal A-Call status");
        }
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;

/** This is a concrete class to create second app popup status changed CpuCommand */
public class SecondAppPopupStatusCommand extends MainStatusNotificationCommand {
    private static final byte INACTIVE = 0;
    private static final byte PENDING = 1;
    private static final byte DISPLAY = 2;
    private static final byte SECOND_APP_POPUP_STATE_MESSAGE_TYPE = 0xF;

    public SecondAppPopupStatusCommand(ESecondAppPopupStatus secondAppPopupStatus) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = SECOND_APP_POPUP_STATE_MESSAGE_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;

        if (secondAppPopupStatus == ESecondAppPopupStatus.INACTIVE) {
            data[DATA_LOW_BYTE_INDEX] = INACTIVE;
        } else if (secondAppPopupStatus == ESecondAppPopupStatus.PENDING) {
            data[DATA_LOW_BYTE_INDEX] = PENDING;
        } else if (secondAppPopupStatus == ESecondAppPopupStatus.DISPLAY) {
            data[DATA_LOW_BYTE_INDEX] = DISPLAY;
        } else {
            throw new IllegalArgumentException("Illegal second app popup status");
        }
    }
}

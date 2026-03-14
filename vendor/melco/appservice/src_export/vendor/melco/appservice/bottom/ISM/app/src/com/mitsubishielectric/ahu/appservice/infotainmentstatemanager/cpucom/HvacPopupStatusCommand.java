/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;

/** This class implements CpuCommand with HVAC popup status */
public final class HvacPopupStatusCommand extends MainStatusNotificationCommand {
    private static final byte HIDE = 0;
    private static final byte SHOW = 1;
    private static final byte HVAC_POPUP_DATA_TYPE = 0xb;

    public HvacPopupStatusCommand(EHvacPopupStatus status) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = HVAC_POPUP_DATA_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;

        if (status == EHvacPopupStatus.SHOW) {
            data[DATA_LOW_BYTE_INDEX] = SHOW;
        } else if (status == EHvacPopupStatus.HIDE) {
            data[DATA_LOW_BYTE_INDEX] = HIDE;
        } else {
            throw new IllegalArgumentException("Illegal HVAC popup status");
        }
    }
}

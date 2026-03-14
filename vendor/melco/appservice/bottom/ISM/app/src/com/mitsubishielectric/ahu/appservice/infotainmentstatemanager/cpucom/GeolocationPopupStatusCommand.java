/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/** This is a concrete class to create geolocation popup status changed CpuCommand */
package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;

public final class GeolocationPopupStatusCommand extends MainStatusNotificationCommand {
    private static final byte HIDE = 0;
    private static final byte SHOW = 1;
    private static final byte GEOLOCATION_STATUS_DATA_TYPE = 0x11;

    public GeolocationPopupStatusCommand(EGeolocationPopupStatus status) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = GEOLOCATION_STATUS_DATA_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;

        if (status == EGeolocationPopupStatus.HIDE) {
            data[DATA_LOW_BYTE_INDEX] = HIDE;
        } else if (status == EGeolocationPopupStatus.SHOW) {
            data[DATA_LOW_BYTE_INDEX] = SHOW;
        } else {
            throw new IllegalArgumentException("Illegal geolocation popup status");
        }
    }
}

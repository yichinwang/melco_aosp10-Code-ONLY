/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;

/**
 * This class represents the inter-CPU command from MCPU to VCPU, which informs VCPU about Main
 * Status Change - USB Map update (the inter-CPU command 0x858F, type 0x13).
 */
public class UsbMapUpdateCommand extends MainStatusNotificationCommand {
    private static final byte NOT_AVAILABLE = 0;
    private static final byte AVAILABLE = 1;
    private static final byte AVAILABLE_USER_OFF = 2;
    private static final byte USB_MAP_UPDATE_MSG_TYPE = 0x13;

    public UsbMapUpdateCommand(EUsbMapUpdate status) {
        data = new byte[3];
        data[0] = USB_MAP_UPDATE_MSG_TYPE;
        data[1] = 0;

        if (status == EUsbMapUpdate.NOT_AVAILABLE) {
            data[2] = NOT_AVAILABLE;
        } else if (status == EUsbMapUpdate.AVAILABLE) {
            data[2] = AVAILABLE;
        } else if (status == EUsbMapUpdate.AVAILABLE_USER_OFF) {
            data[2] = AVAILABLE_USER_OFF;
        } else {
            throw new IllegalArgumentException("Wrong USB Map update status");
        }
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;

/**
 * This class represents the inter-CPU command from MCPU to VCPU, which informs VCPU about Main
 * Status Change - MOTA update (the inter-CPU command 0x858F, type 0x12).
 */
public class MotaUpdateCommand extends MainStatusNotificationCommand {
    private static final byte NOT_AVAILABLE = 0;
    private static final byte AVAILABLE = 1;
    private static final byte MOTA_UPDATE_MSG_TYPE = 0x12;

    public MotaUpdateCommand(EMotaUpdateStatus status) {
        data = new byte[3];
        data[0] = MOTA_UPDATE_MSG_TYPE;
        data[1] = 0;

        if (status == EMotaUpdateStatus.NOT_AVAILABLE) {
            data[2] = NOT_AVAILABLE;
        } else if (status == EMotaUpdateStatus.AVAILABLE) {
            data[2] = AVAILABLE;
        } else {
            throw new IllegalArgumentException("Wrong MOTA update status");
        }
    }
}

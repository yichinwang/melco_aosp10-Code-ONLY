/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;

/**
 * This class represents the inter-CPU command from MCPU to VCPU, which informs VCPU about Main
 * Status Change - TBM FOTA update (the inter-CPU command 0x858F, type 0x14).
 */
public class TbmFotaUpdateCommand extends MainStatusNotificationCommand {
    private static final byte NOT_AVAILABLE = 0;
    private static final byte AVAILABLE = 1;
    private static final byte AVAILABLE_USER_OFF = 2;
    private static final byte TBM_FOTA_UPDATE_MSG_TYPE = 0x14;

    public TbmFotaUpdateCommand(ETbmFotaUpdateStatus status) {
        data = new byte[3];
        data[0] = TBM_FOTA_UPDATE_MSG_TYPE;
        data[1] = 0;

        if (status == ETbmFotaUpdateStatus.NOT_AVAILABLE) {
            data[2] = NOT_AVAILABLE;
        } else if (status == ETbmFotaUpdateStatus.AVAILABLE) {
            data[2] = AVAILABLE;
        } else if (status == ETbmFotaUpdateStatus.AVAILABLE_USER_OFF) {
            data[2] = AVAILABLE_USER_OFF;
        } else {
            throw new IllegalArgumentException("Wrong TBM FOTA update status");
        }
    }
}

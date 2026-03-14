/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;

/**
 * This class represents the inter-CPU command from MCPU to VCPU, which informs VCPU about Main
 * Status Change - TBM FOTA popup display status (the inter-CPU command 0x858F, type 0x15).
 */
public class TbmFotaPopupCommand extends MainStatusNotificationCommand {
    private static final byte STATUS_HIDE = 0;
    private static final byte STATUS_SHOW = 1;
    private static final byte TBM_FOTA_POPUP_MSG_TYPE = 0x15;

    public TbmFotaPopupCommand(ETbmFotaPopupStatus status) {
        data = new byte[3];
        data[0] = TBM_FOTA_POPUP_MSG_TYPE;
        data[1] = 0;

        if (status == ETbmFotaPopupStatus.HIDE) {
            data[2] = STATUS_HIDE;
        } else if (status == ETbmFotaPopupStatus.SHOW) {
            data[2] = STATUS_SHOW;
        } else {
            throw new IllegalArgumentException("Wrong TBM FOTA popup status");
        }
    }
}

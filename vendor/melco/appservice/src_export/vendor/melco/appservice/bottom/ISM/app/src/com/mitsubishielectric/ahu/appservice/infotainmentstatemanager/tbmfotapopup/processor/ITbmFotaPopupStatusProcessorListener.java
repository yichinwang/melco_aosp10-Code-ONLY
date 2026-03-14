/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;

/**
 * This interface is responsible for notification internal listeners about tbm fota popup display
 * status changes
 */
public interface ITbmFotaPopupStatusProcessorListener {
    /**
     * Method to be called when TbmFotaPopup status changes
     *
     * @param status, new TbmFotaPopup status
     */
    void onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus status);
}

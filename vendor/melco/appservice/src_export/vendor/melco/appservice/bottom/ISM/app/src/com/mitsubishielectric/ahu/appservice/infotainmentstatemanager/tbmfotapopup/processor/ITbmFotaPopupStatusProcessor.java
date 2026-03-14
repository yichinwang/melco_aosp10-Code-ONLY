/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;

/** Processes TbmFotaPopup status changing */
public interface ITbmFotaPopupStatusProcessor {
    /**
     * Method to be called when TbmFotaPopup status changes
     *
     * @param status, new TbmFotaPopup status
     */
    void onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus status);
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;

/** Processes TbmFotaUpdate status changing */
public interface ITbmFotaUpdateStatusProcessor {
    /**
     * Method to be called when TbmFotaUpdate status changes
     *
     * @param status, new TbmFotaUpdate status
     */
    void onTbmFotaUpdateStatusNotification(ETbmFotaUpdateStatus status);
}

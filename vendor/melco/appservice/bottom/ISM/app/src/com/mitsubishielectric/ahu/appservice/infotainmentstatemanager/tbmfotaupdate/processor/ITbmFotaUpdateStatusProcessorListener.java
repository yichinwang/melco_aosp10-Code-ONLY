/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;

/**
 * This interface is responsible for notification internal listeners about tbm fota update status
 * changes
 */
public interface ITbmFotaUpdateStatusProcessorListener {
    /**
     * Method to be called when TbmFotaUpdate status changes
     *
     * @param status, new TbmFotaUpdate status
     */
    void onTbmFotaUpdateStatusNotification(ETbmFotaUpdateStatus status);
}

/**
 * @file       ITbmUpdateStatusChangeListener.java
 * @brief      ITbmUpdateStatusChangeListener used to get the update status and action values from TbmFotaHmi
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;

/**
 * @brief Interface implementation for ITbmUpdateStatusChangeListener.
 */
public interface ITbmUpdateStatusChangeListener {

    /**
     * @brief Method to send Tbm Update Status action to TBMFotaService.
     */
    void onTbmUpdateStatusChanged();

    /**
     * @brief Method to send Tbm Update ongoing action to TBMFotaService.
     */
    void onTbmUpdateStatusStart();

    /**
     * @brief Method used to notify one minute user interaction expired in Tbm Popups.
     */
    void onIsmOneMinuteExpiredInTbmUpdate(ETbmFotaUpdateStatus mETbmFotaUpdateStatus);
}

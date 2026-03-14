/**
 * @file       IIsmServiceListener.java
 * @brief      IIsmServiceListener notifies the values received from FOTAHMI
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreejith S
 */

package com.mitsubishielectric.ahu.app.fotahmi.domain.model.ism;

/**
 * @brief Interface implementation for IIsmServiceListener.
 */
public interface IIsmServiceListener {

    /**
     * @brief Method to get Ism System State Change Status in TBMFotaService.
     * @param tbmUpdateStatus : status code of tbm
     */
    void onIsmSystemStateTimed(int tbmUpdateStatus);

    /**
     * @brief Method to get ISM Service connection status in TBMFotaService.
     */
    void onIsmServiceConnected();
}

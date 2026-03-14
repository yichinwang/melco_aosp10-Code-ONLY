/**
 * @file       IIsmServiceListener.java
 * @brief      IIsmServiceListener notifies the values received from FOTAHMI
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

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

    /**
     * @brief Method to dismiss popup when user on/off status is true.
     */
    void onIsmDismissPopup();

    /**
     * @brief Method to send installation finished after time out for TIMED state.
     */
    void onTimeOutTimerExpired();

    /**
     * @brief Method to get SystemState.
     */
    void onEsystemStateChanged(ESystemState eSystemState);

    /**
     * @brief Method to notify TBM HMI that user pressed power button.
     */
    void onPowerButtonPressed();

    /**
     * @brief Method trigger when UserOnOff status changed.
     * @param isUserOnOff : UserOnOff status
     */
    void onUserOnOffStatusChanged(boolean isUserOnOff);

}

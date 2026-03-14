/**
 * @file IIsmServiceListener.java
 * @brief IIsmServiceListener notifies the values received
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.ism;

/**
 * @brief Interface implementation for IIsmServiceListener.
 */
public interface IIsmServiceListener {
    /**
     * @brief Method call on Ism System State timed.
     */
    void onIsmSystemStateTimedOrExitFromTimed();

    /**
     * @brief Method to get ISM Service connection status in ROVFotaService.
     */
    void onIsmServiceConnected();

    /**
     * @param isUserOn -holds current user on off status
     * @brief Method to get user on off status in ROVFotaService.
     */
    void onUserOnOffSateChanged(boolean isUserOn);

    /**
     * Interface method
     */
    void onPowerButtonPressed();

    /**
     * @brief Method to send installation finished after time out for TIMED state.
     */
    void onTimeOutTimerExpired();

    /**
     * @brief Method call on Ism System State FULL.
     */
    void onIsmSystemStateFull();

    /**
     * @brief Method call on Ism System State other than FULL.
     */
    void onIsmSystemStateNonFull();
}

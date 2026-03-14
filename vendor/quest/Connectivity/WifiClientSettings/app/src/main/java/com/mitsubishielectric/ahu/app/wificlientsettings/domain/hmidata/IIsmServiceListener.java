/**
 * @file       IIsmServiceListener.java
 * @brief      IIsmServiceListener notifies the values received from FOTAHMI
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Roney Joseph
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

/**
 * @brief Interface implementation for IIsmServiceListener.
 */
public interface IIsmServiceListener {

    /**
     * @brief Method to get Ism System State Change Status in WifiClientSettings.
     * @param wificlientsettingsStatus : status code of wificlientsettings
     */
    void onIsmSystemStateFull(int wificlientsettingsStatus);

    /**
     * @brief Method to get ISM Service connection status in WifiClientSettings.
     */
    void onIsmServiceConnected();

    /**
     * @brief Function used to notify ism state changed to Timed.
     */
    void onIsmSystemStateChangedtoTimed(boolean status);

}

/**
 * @file      ISxmEngModeNotifications.java
 * @brief     This is the interface class which contains all the notifications which is
 *            passed to Engineering mode.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;

/**
 * @brief Implementation for ISxmEngModeNotifications interface.
 *        Interfaces class for the notifications to Engineering mode.
 */
public interface ISxmEngModeNotifications {

    /**
     * @brief This method is called to notify Engineering mode details.
     * @param engModeInfo : Instance of engineering mode class.
     */
    void onNotifyEngModeParamsUpdate(EngModeInfo engModeInfo);

    /**
     * @brief This method is called to notify factory reset complete.
     * @param status : Baseline reset status.
     */
    void onNotifyBaselineResetComplete(boolean status);

    /**
     * @brief This method is called to notify reset Ivsm.
     * @param status : Status of reset Ivsm.
     */
    void onNotifyResetIvsm(boolean status);

    /**
     * @brief This method is called to notify uart on/off.
     * @param state : State of uart on/off.
     */
    void onNotifyUartConnectionEnabled(boolean state);

}
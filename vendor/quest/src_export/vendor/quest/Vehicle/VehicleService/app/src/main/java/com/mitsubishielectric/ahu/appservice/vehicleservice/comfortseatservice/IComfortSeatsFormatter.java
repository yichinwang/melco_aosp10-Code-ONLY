/**
 * @file       IComfortSeatsFormatter.java
 * @brief      This class handles all the notification related to Comfort seat features.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

public interface IComfortSeatsFormatter {

    /**
     * @brief Notify status for requested property
     * @param kind : setting type
     * @param settingValue : setting value
     */
    void notifyStatus(int kind, int settingValue);

    /**
     * @brief Interface to subscribe for Dd manager notification.
     */
    void subscribeDdListener();

}

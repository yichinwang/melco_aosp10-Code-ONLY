/**
 * @file       ITripFormatDataChangeNotify.java
 * @brief      This interface notifies change in Trip related data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

/**
 * @brief This interface notifies change in Trip related data.
 */
public interface ITripFormatDataChangeNotify {

    /**
     * @brief  This interface notifies the change in kind value.
     * @param  kind : Kind constant of TripService.
     * @param  value : Change kind value.
     */
    void notifyStatus(int kind, float value);

    /**
     * @brief This interface notifies vehicle config value
     * @param kind : Proxi kind
     * @param value : Proxi value.
     */
    void notifyConfigValue(String kind, int value);

}

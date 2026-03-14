/**
 * @file       IEtFormatDataChangeNotify.java
 * @brief      IEtFormatDataChangeNotify is the interface to notify change in data for External
 *             Temperature.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

/**
 * @brief IEtFormatDataChangeNotify is the interface to notify change in data for External
 *        Temperature
 */
public interface IEtFormatDataChangeNotify {

    /**
     * @brief This interface notifies the change in value.
     * @param kind : Kind constant of EtService.
     * @param value : Value of the kind.
     */
    void notifyStatus(int kind, int value);

    /**
     * @brief This interface notifies the config value
     * @param kind : Proxi kind.
     * @param value : Proxi value.
     */
    void notifyConfigValue(String kind, int value);

}

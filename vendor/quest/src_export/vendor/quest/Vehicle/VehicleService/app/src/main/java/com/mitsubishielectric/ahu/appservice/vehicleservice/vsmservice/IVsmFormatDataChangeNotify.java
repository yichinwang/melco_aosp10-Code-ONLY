/**
 * @file       IVsmFormatDataChangeNotify.java
 * @brief      IVsmFormatDataChangeNotify is the interface to notify change in data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

/**
 * @brief IVsmFormatDataChangeNotify is the interface to notify change in data.
 */
public interface IVsmFormatDataChangeNotify {

    /**
     * @brief This interface notifies the change in value.
     * @param kind : Kind constant of EtService.
     * @param value : Value of the kind.
     */
    void notifyStatus(int kind, int value);
}

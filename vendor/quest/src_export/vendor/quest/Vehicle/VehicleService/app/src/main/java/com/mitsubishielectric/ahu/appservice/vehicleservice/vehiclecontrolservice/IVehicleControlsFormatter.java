/**
 * @file       IVehicleControlsFormatter.java
 * @brief      IVehicleControlsFormatter is the interface implementation of VehicleControlsFormatter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

public interface IVehicleControlsFormatter {

    /**
     * @brief Notify status for requested property
     * @param kind : setting type
     * @param settingValue : setting value
     */
    void notifyStatus(int kind, int settingValue);

    /**
     * @brief : This method is used to subscribe dd listener.
     */
    void subscribeDdListener();


}

/**
 * @file       IVehiclePwrServiceListener.java
 * @brief      IVehiclePwrServiceListener notifies the service notification from
 *             VehiclePowerServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power;

/**
 * @brief IVehiclePwrServiceListener notifies the service notification from VehiclePowerServiceManager.
 */
public interface IVehiclePwrServiceListener {

    /**
     * @brief Interface to notify App Start notification.
     */
    void notifyAppStart();

    /**
     * @brief Interface to notify App Restart notification.
     */
    void notifyAppRestart();

    /**
     * @brief Interface to notify App Stop notification.
     */
    void notifyAppStop();

    /**
     * @brief Interface to notify App Resume notification.
     */
    void notifyAppResume();
}

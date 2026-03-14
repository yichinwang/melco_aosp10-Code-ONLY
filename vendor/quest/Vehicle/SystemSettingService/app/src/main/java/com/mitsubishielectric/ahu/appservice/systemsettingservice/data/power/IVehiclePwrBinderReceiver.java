/**
 * @file       IVehiclePwrBinderReceiver.java
 * @brief      Interface to notify that VehiclePowerServiceManager Binder is received.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.power;

/**
 * @brief Interface to notify that VehiclePowerServiceManager Binder is received.
 */
public interface IVehiclePwrBinderReceiver {

    /**
     * @brief Interface to notify VehiclePowerServiceManager Binder is received.
     */
    void onVehiclePwrManagerBinderReceived();

    /**
     * @brief Method to register for VehiclePowerServiceManager Binder notification.
     */
    void registerVehiclePwrManagerBinderReceiver();

}

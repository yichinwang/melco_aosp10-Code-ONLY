/**
 * @file       IIsmBinderReceiver.java
 * @brief      Interface to notify that VehiclePowerServiceManager Binder is received.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism;

/**
 * @brief Interface to notify that VehiclePowerServiceManager Binder is received.
 */
public interface IIsmBinderReceiver {

    /**
     * @brief Interface to notify IsmManager Binder is received.
     */
    void onIsmBinderReceived();

    /**
     * @brief Method to register for VIsmManager Binder notification.
     */
    void registerIsmBinderReceiver();
}

/**
 * @file        PhoneServiceVehicleEventListener.java
 * @brief       This file contains the INotifyVehicle event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyVehicle;

/**
 * @brief   Implementation for PhoneServiceVehicleEventListener class. PhoneServiceVehicleEventListener contains
 *          the implementations for listening the events from Service.
 */
public class PhoneServiceVehicleEventListener extends INotifyVehicle.Stub {

    /**
     * Variable to store object of PhoneServiceEventHandler
     */
    private final PhoneServiceEventHandler mPhoneServiceEventHandler;

    /**
     * @brief PhoneServiceVehicleEventListener constructor
     * @param phoneServiceEventHandler : object of PhoneServiceEventHandler
     */
    PhoneServiceVehicleEventListener(PhoneServiceEventHandler phoneServiceEventHandler) {
        mPhoneServiceEventHandler = phoneServiceEventHandler;
    }

    /**
     * @brief This Override method notify call availability status.
     * @param isCallActive : call active or not (True/ false).
     */
    @Override
    public void activeCallAvailabilityChanged(boolean isCallActive) throws RemoteException {
        // Need to implement
    }


    /**
     * @brief This Override method notify call availability status.
     * @param isCallActive : call active or not (True/ false).
     */
    @Override
    public void activeThreeWayCallAvailabilityChanged(boolean isCallActive) throws RemoteException {
        // Need to implement
    }
}

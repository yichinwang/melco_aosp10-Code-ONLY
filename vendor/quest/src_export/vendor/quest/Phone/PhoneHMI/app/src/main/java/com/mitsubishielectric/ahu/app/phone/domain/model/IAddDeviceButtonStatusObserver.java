/**
 * @file        IAddDeviceButtonStatusObserver.java
 * @brief       Observer Interface class for handling "Add Device" button state change status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * Observer Interface class for handling "Add Device" button state change status.
 */
public interface IAddDeviceButtonStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Method used change "Add device" button state.
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    void onAddDeviceButtonStateChanged(boolean enableStatus);
}

/**
 * @file        IMultiPhoneStatusObserver.java
 * @brief       Observer Interface class for handling multi phone support status changed event.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief  Interface for handling Multi phone support status changed event.
 */
public interface IMultiPhoneStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to notify the multi phone support changes.
     * @param status : Hold the multi phone support status value.
     */
    void onMultiPhoneStatusChanged(boolean status);
}

/**
 * @file        ISystemTimeChangeEventListener.java
 * @brief       This interface will notify System Time
 *              changes from receiver to ConnectionPolicyManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Arya Krishna
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

/**
 * @brief This interface will notify the System time change.
 */
public interface ISystemTimeChangeEventListener {

    /**
     * @brief Method triggered when current System time has changed.
     */
    void notifySystemTimeChanged();
}

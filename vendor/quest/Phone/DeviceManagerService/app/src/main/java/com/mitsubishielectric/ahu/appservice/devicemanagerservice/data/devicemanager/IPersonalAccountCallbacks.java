/**
 * @file        IPersonalAccountCallbacks.java
 * @brief       This interface will notify the data changes in
 *              PersonalAccountManager to ConnectionPolicyManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vijay Anand R
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

/**
 * @brief This interface will notify the data changes in personalAccountManager
 *        to ConnectionPolicyManager
 */
public interface IPersonalAccountCallbacks {

    /**
     * @brief Method triggered when user profile changed.
     * @param changedStatus : changed account status
     */
    void notifyPersonalAccountChanged(int changedStatus);
}

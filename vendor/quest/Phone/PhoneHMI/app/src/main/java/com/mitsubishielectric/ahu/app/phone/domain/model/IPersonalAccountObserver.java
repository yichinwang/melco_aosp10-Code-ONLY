/**
 * @file        IPersonalAccountObserver.java
 * @brief       Observer Interface class for personal account status change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vijay Anand R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief Observer Interface class for personal account status change.
 */
public interface IPersonalAccountObserver  extends IPhoneBaseObserver {

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    void onPersonalAccountStatusChanged(int updateStatus);
}

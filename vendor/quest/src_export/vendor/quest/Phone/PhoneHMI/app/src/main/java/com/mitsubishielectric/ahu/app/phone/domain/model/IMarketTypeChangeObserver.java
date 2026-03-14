/**
 * @file        IMarketTypeChangeObserver.java
 * @brief       Observer Interface class for handling market type change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Venkatesh J
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;


/**
 * @brief   This Interface class is used for notifying market type change status to
 *          PhoneBookModel,RecentsModel,DeviceDetailsModel classes.
 */

public interface IMarketTypeChangeObserver extends IPhoneBaseObserver {

    /**
     *@brief Method used to notify market type change.
     *@param  marketType : market type.
     */
    void notifyMarketTypeChanged(int marketType);
}

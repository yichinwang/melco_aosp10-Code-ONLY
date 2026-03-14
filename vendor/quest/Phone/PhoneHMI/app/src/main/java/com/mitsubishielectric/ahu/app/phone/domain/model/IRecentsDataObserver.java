/**
 * @file        IRecentsDataObserver.java
 * @brief       Observer Interface class for handling recents data status change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import java.util.List;

/**
 * @brief   This Interface class is used for notifying recents list change status to
 *          RecentsModel class.
 */
public interface IRecentsDataObserver extends IPhoneBaseObserver {

    /**
     * Method used for notifying recents status changes.
     * @param deviceId : Represents the device id.
     * @param recentsListSize : Represents the recents list size.
     */
    void notifyRecentsListChanged(String deviceId, int recentsListSize);

    /**
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    void notifyZeroRecentList(String deviceId);

    /**
     *@brief Method used to notify emergency number changes
     *@param  emergencyNumbers : List of emergency/tow numbers.
     */
    void notifyEmergencyNumberChanged(List<String> emergencyNumbers);

}
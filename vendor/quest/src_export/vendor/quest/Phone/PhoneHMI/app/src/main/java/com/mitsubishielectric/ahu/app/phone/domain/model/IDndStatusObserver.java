/**
 * @file        IDndStatusObserver.java
 * @brief       Observer Interface class for handling global DND status change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief  Interface for handling global DND status change.
 */
public interface IDndStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    void onGlobalDndStatusChange(boolean status);

    /**
     * @brief This method is used to notify the missed call notification status.
     * @param value : represents the status of missed call notification
     */
    void notifyMissedCallsMessageStatus(boolean value);
}

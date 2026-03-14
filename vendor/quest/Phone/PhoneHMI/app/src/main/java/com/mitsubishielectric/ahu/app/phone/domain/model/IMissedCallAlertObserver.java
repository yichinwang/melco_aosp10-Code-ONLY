/**
 * @file        IMissedCallAlertObserver.java
 * @brief       This interface class is used  to notify on missed call count on DND mode
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief This interface class is used  to notify on missed call count on DND mode.
 */
interface IMissedCallAlertObserver extends IPhoneBaseObserver {

    /**
     * @brief Method to notify dnd status change
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    void notifyDndStatusChanged(boolean status, String  deviceId);

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    void notifyMissedCallCounterChanged(int count, String  deviceId);
}
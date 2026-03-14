/**
 * @file        Notifications.java
 * @brief       This class is used get the notification information
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.app.phone.notifications;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;

/**
 * @brief This class is used get the notification information
 */
public class Notifications {
    /**
     * Variable used to store mNotificationId
     */
    private int mNotificationId;

    /**
     * Variable used to store device id
     */
    private String mDeviceId;

    /**
     * Variable represents phone number from  which miss call is triggered.
     */
    private String mDisplayName;

    /**
     * Variable used to store missed call count

     */
    private int mMissedCallCount = PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO;

    /**
     * @brief Getter method to get notification id
     * @return int : notification id will be returned as integer
     */
    public int getNotificationId() {
        return mNotificationId;
    }

    /**
     * @brief : setter method to set notification id
     * @param notificationId : Notification id as integer
     */
    public void setNotificationId(int notificationId) {
        this.mNotificationId = notificationId;
    }

    /**
     * @brief : setter method to set phone number/contact name from which miss call is triggered.
     * @param displayName :  Setter method for phone number/contact name from which
     *                       miss call is triggered
     */
    public void setDisplayName(String displayName) {
        this.mDisplayName = displayName;
    }

    /**
     * @brief : Getter method to get phone number/contact name from which miss call is triggered.
     * @return String : phone number/contact name from which miss call is triggered,
     *                  will be returned as String
     */
    public String getDisplayName() {
        return mDisplayName;
    }

    /**
     * @brief Getter method to get device id
     * @return String : device id will be returned as String
     */
    public String getDeviceId() {
        return mDeviceId;
    }

    /**
     * @brief : setter method to set notification id
     * @param deviceId : device id as String
     */
    public void setDeviceId(String deviceId) {
        this.mDeviceId = deviceId;
    }

    /**
     * @brief  Getter method to get missed call count
     * @return int : missed call count will be returned as integer
     */
    public int getMissedCallCount() {
        return mMissedCallCount;
    }

    /**
     * @brief : setter method to set missed call count
     * @param count : represents the missed call count.
     */
    public void setMissedCallCount(int count) {
        this.mMissedCallCount = count;
    }

    /**
     * @brief Method to return Notifications values in String format
     * @return String : value of Notifications
     */
    @Override
    public String toString() {
        return "Device ID :: " + mDeviceId
                + " Notification id :: " + mNotificationId
                + " MissedCallCount :: " + mMissedCallCount
                + " DisplayName :: " + mDisplayName;
    }
}



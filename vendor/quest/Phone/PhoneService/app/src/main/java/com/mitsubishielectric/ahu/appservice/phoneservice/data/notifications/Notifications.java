/**
 * @file        Notifications.java
 * @brief       This class is used get the notification information
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.notifications;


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
     * @brief : Getter method to get notification id
     * @return notification id will be returned as integer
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
     * @brief : Getter method to get device id
     * @return device id will be returned as String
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
}

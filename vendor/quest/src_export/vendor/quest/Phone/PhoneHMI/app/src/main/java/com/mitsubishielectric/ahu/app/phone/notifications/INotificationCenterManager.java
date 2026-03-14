/**
 * @file        INotificationCenterManager.java
 * @brief       This interface handles the Notification management
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.app.phone.notifications;

import android.content.Context;
import android.content.Intent;

public interface INotificationCenterManager {

    /**
     * @brief Method to cancel an existing notification
     * @param notificationId : Unique notification id
     * @param deviceId : represents the device id.
     */
    void cancelNotification(int notificationId, String deviceId);

    /**
     * @brief Method to process the received intent through broadcastreceiver
     * @param intent : Intent through receiver
     * @param context : context
     */
    void processNotificationIntent(Intent intent, Context context);

    /**
     * @brief Method to get missed call count for a given device id.
     * @param deviceId : represents the device id.
     * @return : returns missed call count.
     */
    int getMissedCallCount(String deviceId);

    /**
     * @brief Method to remove notification item with given notification id from list.
     * @param notificationId : represents the notification id.
     */
    void deleteNotification(int notificationId);
}

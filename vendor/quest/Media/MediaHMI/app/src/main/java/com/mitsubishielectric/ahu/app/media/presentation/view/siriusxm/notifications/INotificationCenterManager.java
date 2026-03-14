/**
 * @file        INotificationCenterManager.java
 * @brief       This interface handles the Notification management.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.notifications;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;

import java.util.List;

/**
 * @brief Thin Interface is for
 * {@link com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.notifications.NotificationCenterManager}
 */
public interface INotificationCenterManager {

    /**
     * @brief Method to display notification in notification center.
     * @param userMessageInfo : Object of UserMessageInfo class.
     */
    void displayNotification(UserMessageInfo userMessageInfo);

    /**
     * @brief Method to remove notifications on expire.
     * @param guidList : List of expired notification guid.
     */
    void removeNotifications(List<String> guidList);

    /**
     * @brief Method to add all notifications to center on profile change event.
     * @param userMessageInfoList : List of UserMessageInfo.
     */
    void addAllNotifications(List<UserMessageInfo> userMessageInfoList);

    /**
     * @brief Method used to unregister receiver.
     */
    void unRegisterReceiver();
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 *
 * This is used to work with {@link android.service.notification.StatusBarNotification} notifications
 */
public interface MeaaNotificationController {
    /**
     * Removes all notifications
     */
    void removeAllNotifications();

    /**
     * Removes notification by its tag
     * @param tag {@link android.service.notification.StatusBarNotification} notification's tag
     */
    void removeNotification(String tag);
}

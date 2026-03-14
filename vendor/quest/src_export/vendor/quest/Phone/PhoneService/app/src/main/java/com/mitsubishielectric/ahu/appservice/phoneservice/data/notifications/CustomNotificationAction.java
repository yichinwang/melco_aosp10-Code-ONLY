/**
 * @file        CustomNotificationAction.java
 * @brief       This class creates a CustomNotificationAction for using in NotificationCenterManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Merlin
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.notifications;

import android.app.PendingIntent;

/**
 * @brief Class that creates a custom action provided to a notification builder
 */
public final class CustomNotificationAction {

    /**
     * Drawable resource ID.
     */
    private int mActionIconId;

    /**
     * Text to be shown on action button.
     */
    private String mActionText;

    /**
     * Action to be performed on button click.
     */
    private PendingIntent mActionIntent;

    /**
     * @brief Constructor of CustomNotificationAction.
     * @param actionIconId : Resource id of action drawable
     * @param actionText : Action button text
     * @param actionIntent : PendingIntent to be triggered on click
     */
    public CustomNotificationAction(int actionIconId, String actionText, PendingIntent actionIntent) {
        this.mActionIconId = actionIconId;
        this.mActionText = actionText;
        this.mActionIntent = actionIntent;
    }


    /**
     * @brief Function for getting Drawable resource ID
     * @return int : Resource ID of drawable
     */
    public int getActionIconId() {
        return mActionIconId;
    }

    /**
     * @brief Function for getting button text
     * @return String : Text to be shown on action button
     */
    public String getActionText() {
        return mActionText;
    }


    /**
     * @brief Function for getting Action to be performed onclick
     * @return PendingIntent : PendingIntent to be triggered.
     */
    public PendingIntent getActionIntent() {
        return mActionIntent;
    }
}

/**
 * @file        IPersonalAccountBroadcastInterface.java
 * @brief       This class defines the interfaces for calling broadcast to other modules
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Tony.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.Bundle;


/**
 * @brief IPersonalAccountBroadcastInterface contains the functions to broadcast the notifications to other module
 */
public interface IPersonalAccountBroadcastInterface {

    /**
     * @brief Function to invoke the broadcast
     * @param notificationType : Type of the notification
     * @param bundle : Bundle contains extra information to callback;
     */
    void broadcastCallbacks(int notificationType, Bundle bundle);

    /**
     * @brief Function to invoke the broadcast
     * @param notificationType : Type of the notification
     */
    void broadcastEventNotificationCallbacks(int notificationType);

}

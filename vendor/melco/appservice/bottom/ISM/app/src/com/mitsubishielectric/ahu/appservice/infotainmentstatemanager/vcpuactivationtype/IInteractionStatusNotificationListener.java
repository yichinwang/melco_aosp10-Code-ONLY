/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

/** Interface for internal listener of 'Interaction status notification (8580h)' */
public interface IInteractionStatusNotificationListener {
    /** Method to be called when 'Interaction status notification (8580h)' is received from V-CPU */
    void onInteractionStatusNotification();
}

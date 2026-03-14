/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus;

/** Processes driver door status changing received from V-CPU */
public interface IDoorStatusNotificationProcessor {

    /**
     * Method to be called when driver door status changed
     *
     * @param status, new driver door status
     */
    void onDoorStatusNotification(EDriverDoorStatus status);
}

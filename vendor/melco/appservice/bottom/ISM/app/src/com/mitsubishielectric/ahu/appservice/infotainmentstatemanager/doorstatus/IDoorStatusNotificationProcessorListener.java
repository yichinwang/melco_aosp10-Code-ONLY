/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus;

/** Notification interface to inform internal subscribers on DriverDoorStatus changes */
public interface IDoorStatusNotificationProcessorListener {

    /**
     * Notifies the listeners that the driver door status changed
     *
     * @param status, new driver door status
     */
    void onDoorStatusChanged(EDriverDoorStatus status);
}

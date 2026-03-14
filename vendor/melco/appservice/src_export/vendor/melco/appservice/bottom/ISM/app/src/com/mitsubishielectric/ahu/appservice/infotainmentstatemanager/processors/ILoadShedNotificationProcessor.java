/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

/** Interface for processing Load Shed status */
public interface ILoadShedNotificationProcessor {
    /**
     * method to be called when Load Shed state is received from V-CPU
     *
     * @param loadShedState - true if Load Shed is ON, false otherwise
     */
    void onLoadShedNotification(boolean loadShedState);
}

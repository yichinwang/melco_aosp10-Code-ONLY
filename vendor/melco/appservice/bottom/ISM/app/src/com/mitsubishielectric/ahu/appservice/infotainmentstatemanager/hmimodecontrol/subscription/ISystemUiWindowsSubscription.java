/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;

/** Interface for HMI display status subscription */
public interface ISystemUiWindowsSubscription {
    /**
     * Subscribes listener for HMI display status changes and notifies current display mode to the
     * listener
     *
     * @param systemUiWindowsListener listener
     */
    void subscribeISystemUiWindows(ISystemUiWindowsListener systemUiWindowsListener);

    /**
     * Subscribes listener for HMI display status changes without notifying current display mode
     *
     * @param systemUiWindowsListener listener
     */
    void subscribeISystemUiWindowsWoNotification(ISystemUiWindowsListener systemUiWindowsListener);

    /**
     * Unsubscribes listener from HMI display status changes
     *
     * @param systemUiWindowsListener listener
     */
    void unsubscribeSystemUiWindows(ISystemUiWindowsListener systemUiWindowsListener);
}

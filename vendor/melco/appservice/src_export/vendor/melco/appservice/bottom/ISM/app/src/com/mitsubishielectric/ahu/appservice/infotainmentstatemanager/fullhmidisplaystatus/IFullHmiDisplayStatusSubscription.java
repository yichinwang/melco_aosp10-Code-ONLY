/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFullHmiDisplayStatusListener;

/** This interface describe external subscriptions for Full HMI display status changed */
public interface IFullHmiDisplayStatusSubscription {

    /**
     * Subscribes listener to Full HMI screen display status and notify current Full HMI display
     * status to the listener
     *
     * @param listener Full HMI display status listener
     */
    void subscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener listener);

    /**
     * Subscribes listener to Full HMI screen display status without notifying current Full HMI
     * display status
     *
     * @param listener Full HMI display status listener
     */
    void subscribeFullHmiDisplayStatusWoNotification(IFullHmiDisplayStatusListener listener);

    /**
     * Unsubscribes listener from Full HMI screen display status
     *
     * @param listener Full HMI display status listener
     */
    void unsubscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener listener);

    /**
     * Current full HMI display status
     *
     * @return true if "fullHmiDisplayed" notification was received from SystemUI, false otherwise
     */
    boolean getFullHmiDisplayStatus();
}

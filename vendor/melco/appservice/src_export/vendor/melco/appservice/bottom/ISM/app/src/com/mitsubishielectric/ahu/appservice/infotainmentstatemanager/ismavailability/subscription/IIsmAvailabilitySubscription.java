/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IIsmServiceAvailabilityListener;

/** This interface describe external subscriptions for ISM availability status changed */
public interface IIsmAvailabilitySubscription {

    /**
     * Subscribes listener to ISM availability status and notifies current ISM availability status
     * to the listener
     *
     * @param listener ISM availability status listener
     */
    void subscribeIsmServiceAvailability(IIsmServiceAvailabilityListener listener);

    /**
     * Unsubscribes listener from ISM availability status
     *
     * @param listener ISM availability status listener
     */
    void unsubscribeIsmServiceAvailability(IIsmServiceAvailabilityListener listener);
}

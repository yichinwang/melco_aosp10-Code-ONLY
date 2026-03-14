/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;

/**
 * This interface is intended to subscription to change availability state from ISM
 */
public interface IIsmAvailabilityChange {

    /**
     * Register {@param listener} for receive notifications
     */
    void subscribeAvailability(IAvailabilityChangeListener listener);

    /**
     * Unregister {@param listener} for receive notifications
     */
    void unsubscribeAvailability(IAvailabilityChangeListener listener);
}

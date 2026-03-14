/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;

public interface IAvailabilityStateSubscription {
    /**
     * Performs subscription of a listener to Availability changes of system resources and notifies
     * current availability state for each EAvailabilityType
     *
     * @param listener: callback which should be provided by client. Will be called whenever
     *     availability of any system resource in EAvailabilityType changes.
     */
    void subscribeAvailability(IAvailabilityChangeListener listener);

    /**
     * Performs subscription of a listener to Availability changes of system resources. Doesn't
     * notify current availability states
     *
     * @param listener: callback which should be provided by client. Will be called whenever
     *     availability of any system resource in EAvailabilityType changes.
     */
    void subscribeAvailabilityWoNotification(IAvailabilityChangeListener listener);

    /**
     * Cancels subscriptions of a listener to Availability changes updates.
     *
     * @param listener: callback to be unsubscribed.
     */
    void unsubscribeAvailability(IAvailabilityChangeListener listener);

    /**
     * Returns availability state for given availability type
     *
     * @param availabilityType type of availability user wants to get, EAvailabilityType
     * @return availability state, EAvailabilityState
     */
    EAvailabilityState getAvailability(EAvailabilityType availabilityType);
}

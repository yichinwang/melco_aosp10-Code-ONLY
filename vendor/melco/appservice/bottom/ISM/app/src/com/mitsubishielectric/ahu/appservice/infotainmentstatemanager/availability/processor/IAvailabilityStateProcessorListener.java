/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;

public interface IAvailabilityStateProcessorListener {
    /**
     * onStateChanged performs corresponding actions when availability of system resources changes.
     *
     * @param availabilityType: Type of resource which availability was changed
     * @param state: boolean state of availability true for available, false for unavailable
     */
    void onStateChanged(EAvailabilityType availabilityType, boolean state);
}

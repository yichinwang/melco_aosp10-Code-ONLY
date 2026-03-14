/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription;

/** Interface to inform the status of whether ISM API is available/locked */
public interface IIsmLockListener {

    /**
     * Method to be called when ISM Service availability status changed
     *
     * @param isAvailable - new ISM availability status
     */
    void onIsmAvailabilityChanged(boolean isAvailable);
}

/**
 * @file      AvailabilityError.java
 * @brief     This is exception class for the image drawable access from the resource project
 *            beyond the limit.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception;

/**
 * @breif Exception class to provide the feature availability access error.
 */
public class AvailabilityError extends StatusUpdateException {

    /**
     * @brief Default constructor*/
    public AvailabilityError(String msg) {
        super(msg);
    }
}

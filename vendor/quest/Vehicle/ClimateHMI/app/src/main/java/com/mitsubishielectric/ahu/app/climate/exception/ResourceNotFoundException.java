/**
 * @file      ImageNotFoundError.java
 * @brief     This is exception class for the climate popup builder error from while showing the popup
 *             beyond the limit.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.exception;

/**
 * @breif Exception class to provide the popup access error.
 */
public class ResourceNotFoundException extends Exception {

    /**
     * @brief Default constructor*/
    public ResourceNotFoundException(String msg) {
        super(msg);
    }
}

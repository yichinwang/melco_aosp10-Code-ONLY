/**
 * @file      StatusUpdateException.java
 * @brief     This is exception class for the climate popup and status updater builder
 *             error from while showing the popup beyond the limit.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception;

/**
 * @breif Exception class to provide the status access error.
 */
public class StatusUpdateException extends Exception {

    /**
     * @brief Default constructor*/
    public StatusUpdateException(String msg) {
        super(msg);
    }

    /**
     * @brief Method will return exception message.
     * @return String : exception message.
     */
    @Override
    public String getMessage() {
        String message;
        if (super.getMessage() == null) {
            message =  "StatusUpdateException";
        } else {
            message = super.getMessage();
        }
        return message;
    }
}

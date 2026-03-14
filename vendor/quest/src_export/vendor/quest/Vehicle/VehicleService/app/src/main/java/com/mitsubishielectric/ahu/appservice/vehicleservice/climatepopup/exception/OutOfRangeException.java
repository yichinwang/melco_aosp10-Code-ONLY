/**
 * @file      OutOfRangeException.java
 * @brief     This is exception class for the blower speed limit exception.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception;

/**
 * @breif Exception class to provide the blower speed out of range exception.
 */
public class OutOfRangeException extends PopupBuilderException {

    /**
     * @brief Default constructor*/
    public OutOfRangeException(String msg) {
        super(msg);
    }
}

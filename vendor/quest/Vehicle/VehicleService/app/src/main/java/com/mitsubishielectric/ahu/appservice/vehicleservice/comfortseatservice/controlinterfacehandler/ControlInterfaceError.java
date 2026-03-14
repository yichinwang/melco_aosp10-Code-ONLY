/**
 * @file       ControlInterfaceError.java
 * @brief      ControlInterfaceError class to provide the api error handler.
 *             provide primary interface validation for the control input data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

/**
 * @breif Class to handle the control api error.
 */
public class ControlInterfaceError extends Exception {

    /**
     * @brief Default constructor*/
    ControlInterfaceError(String msg) {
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

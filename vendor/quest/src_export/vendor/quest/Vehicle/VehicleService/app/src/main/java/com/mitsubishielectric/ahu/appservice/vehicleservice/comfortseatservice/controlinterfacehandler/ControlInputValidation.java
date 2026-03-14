/**
 * @file       ControlInputValidation.java
 * @brief      ControlInputValidation interface class to provide the api error handler.
 *             provide primary interface validation for the control input data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlInterfaceConstant;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlListener;

/**
 * @breif Class to handle the primary validation of the comfort control api input.
 */
interface ControlInputValidation {

    /**
     * @breif Method to validate the user input details, Like user given control item id
     *        and control state value.
     * @param controlId Current control id.
     * @param status Current control state.
     * @return Is both valid or not.
     */
    static boolean isValidDetails(int controlId, int status) {
        return isValidControlItemId(controlId) && isValidControlState(status);
    }

    /**
     * @breif Method to validate the user ControlItemId state input.
     * @param controlId Given ControlItemId state.
     * @return Is Valid or not.
     */
    static boolean isValidControlItemId(int controlId) {
        return controlId == ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT
                || controlId == ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT
                || controlId == ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT
                || controlId == ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT
                || controlId == ControlInterfaceConstant.ControlItemId.MIRROR_DIMMER
                || controlId == ControlInterfaceConstant.ControlItemId.HEATED_STEERING_WHEEL
                || controlId == ControlInterfaceConstant.ControlItemId.BED_LOWERING_MODE;
    }

    /**
     * @breif Method to validate the user ControlState state input.
     * @param status Given ControlState state.
     * @return Is Valid or not.
     */
    static boolean isValidControlState(int status) {
        return status == ControlInterfaceConstant.ControlState.PRESSED
                || status == ControlInterfaceConstant.ControlState.RELEASED;
    }

    /**
     * @breif Method to validate the user input listener.
     * @param listener Given Item state listener.
     * @return Is Valid or not.
     */
    static boolean isValidListener(IComfortControlListener listener) {
        return null != listener;
    }
}

/**
 * @file       Constant.java
 * @brief      Constant class to provide Constant for the message data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

/**
 * @breif Class to provide the message details constant.
 */
interface Constant {

    /**
     * Instance for constant.
     */
    int DEFAULT_INDEX = 0;

    /**
     * Instance for constant.
     */
    String CONTROL_ITEM = "ITEM_ID";

    /**
     * Instance for constant.
     */
    String CONTROL_LEVEL = "CONTROL_LEVEL";

    /**
     * Instance for constant.
     */
    String CONTROL_STATUS = "CONTROL_STATUS";

    /**
     * Instance for constant.
     */
    String SEAT_POSITION = "SEAT_POSITION";

    /**
     * Instance of Message constant.
     */
    String TAG = "COMFORT_CONTROL_INTERFACE";

    /**
     * Instance of Message constant.
     */
    String DRV_SEND_MSG = "updateDrvHeatedSeat: ";

    /**
     * Instance of Message constant.
     */
    String DRV_HEATED_ERROR_MSG = "DrvHeatedSeat update error: ";

    /**
     * Instance of Message constant.
     */
    String DRV_VENTED_SEND_MSG = "updateDrvVentedSeat: ";

    /**
     * Instance of Message constant.
     */
    String DRV_VENTED_ERROR_MSG = "DrvVentedSeat update error:";

    /**
     * Instance of Message constant.
     */
    String PSG_SEND_MSG = "updatePsgHeatedSeat: ";

    /**
     * Instance of Message constant.
     */
    String PSG_HEATED_ERROR_MSG = "PsgHeatedSeat update error: ";

    /**
     * Instance of Message constant.
     */
    String PSG_VENTED_SEND_MSG = "updatePsgVentedSeat: ";

    /**
     * Instance of Message constant.
     */
    String EC_MIRROR_SEND_MSG = "Ec Mirror : ";

    /**
     * Instance of Message constant.
     */
    String BED_LOWERING_MODE_SEND_MSG = "Bed Lowering Mode : ";

    /**
     * Instance of Message constant.
     */
    String HEATED_STEERING_SEND_MSG = "updateHeatedSteeringWheel: ";

    /**
     * Instance of Message constant.
     */
    String PSG_VENTED_ERROR_MSG = "PsgVentedSeat update error:";

    /**
     * Instance of Message constant.
     */
    String STATUS_DETAILS = "Status details :";

    /**
     * Instance of Message constant.
     */
    String STATUS_LEVEL = "Max Level :";

    /**
     * Instance of Message constant.
     */
    String STATUS_POSITION = "DrvSeat Position :";

    /**
     * Instance of Message constant.
     */
    String CURRENT_STATUS = "Current :";

    /**
     * Instance of Message constant.
     */
    String CURRENT_WORKING_STATUS = "Current working status :";

    /**
     * Instance of Message constant.
     */
    String CURRENT_ERROR_STATUS = "Current errror status :";

    /**
     * Instance of Message constant.
     */
    String CURRENT_CONTROL_ID = "Current item id :";

    /**
     * Instance of Message constant.
     */
    String DEFAULT_CASE = "Current Item not matched :";

    /**
     * Instance of Message constant.
     */
    String FAILED_WORKING_STATUS = "Failed Working status for :";

    /**
     * Instance of Message constant.
     */
    String ERROR_WORKING_STATUS = "Error status for :";

    /**
     * Instance of Message constant.
     */
    String INVALID_DETAILS = "Invalid Control id :";

    /**
     * Instance of Message constant.
     */
    String INVALID_STATUS = "Invalid Control status :";

    /**
     * Instance of Message constant.
     */
    String INVALID_SET_METHOD = " Given for the Method setControlItemStatus(id, status)";

    /**
     * Instance of Message constant.
     */
    String INVALID_GET_METHOD = " Given for the Method getControlItemStatus(id)";

    /**
     * Instance of Message constant.
     */
    String NULL_LISTENER = " Given listener is null";

    /**
     * Instance of Message constant.
     */
    String HEATED_SEAT_ZONE = "Heated seat zone :";

    /**
     * Instance of Message constant.
     */
    String VENTED_SEAT_ZONE = "Heated seat zone :";

    /**
     * Instance of Message constant.
     */
    String STATUS_VALUE = "Status value : ";

    /**
     * Instance of Message constant.
     */
    String NULL_AVAILABLE = "Handler  is null :";

    /**
     * Instance of Message constant.
     */
    String VENTED_ERROR_UPDATE_ZONE = "Vented seat error update :";

    /**
     * Instance of Message constant.
     */
    String HEATED_ERROR_UPDATE_ZONE = "Heated seat error update :";

    /**
     * Instance of Message constant.
     */
    String WORKING_STATUS_UPDATE = "Comfort working status update :";

    /**
     * Instance of Message constant.
     */
    String LISTENER_NOT_REGISTER = "Listener is not yet register.";

    /**
     * Instance of Message constant.
     */
    String NOT_NEED_HANDLE = "No Need to handle Press status";
}

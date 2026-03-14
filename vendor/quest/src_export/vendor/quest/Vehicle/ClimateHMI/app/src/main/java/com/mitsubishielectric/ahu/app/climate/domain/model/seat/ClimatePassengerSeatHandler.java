/**
 * @file        ClimatePassengerSeatHandler.java
 * @brief       ClimatePassengerSeatHandler class to handel message of the climate seat to handle
 *              the communication between the service and the different part of the seat climate fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.INITIAL_VISIBILITY_UPDATE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/***
 * @breif Class to handle the passenger data change*/

public class ClimatePassengerSeatHandler extends Handler {

    /**
     * Instance of the updater.
     */
    private IClimatePassengerModelNotify mUpdater;

    /**
     * Variable to store heated seat working status.
     */
    private int mHeatedSeatWorkingSts = Constants.CLIMATE_SEAT_FEATURE_WORKING;

    /**
     * Variable to store vented seat working status.
     */
    private int mVentedSeatWorkingSts = Constants.CLIMATE_SEAT_FEATURE_WORKING;

    /**
     * Variable to store heated seat working status.
     */
    private int mFlHeatedFaultSts = Constants.COMFORT_FAULT_NOT_PRESENT;

    /**
     * Variable to store heated seat working status.
     */
    private int mFrHeatedFaultSts = Constants.COMFORT_FAULT_NOT_PRESENT;

    /**
     * Variable to store heated seat working status.
     */
    private int mFlVentedFaultSts = Constants.COMFORT_FAULT_NOT_PRESENT;

    /**
     * Variable to store heated seat working status.
     */
    private int mFrVentedFaultSts = Constants.COMFORT_FAULT_NOT_PRESENT;

    /**
     * Variable to set LogUtility object
     */
    private LogUtility mLogUtility;

    /**
     * @breif Default constructor
     */
    ClimatePassengerSeatHandler(IClimatePassengerModelNotify updater) {
        mUpdater = updater;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Message handler method
     * @param msg  Message from handler
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        Bundle bundle = msg.getData();
        int propertyType = bundle.getInt(Constants.KEY_PROPERTY_TYPE);
        int status = bundle.getInt(Constants.KEY_STATUS);

        TraceLog.log(TAG, "propertyType = " + propertyType + " value = " + status);
        mLogUtility.info(Constants.LOG_CLIMATE_PASSENGER_SEAT_HANDLER,  new Integer[]{propertyType, status});

        if (mUpdater != null) {
            switch (propertyType) {
                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                    if ((getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.LEFT
                            && mFlHeatedFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mHeatedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING)
                            || (status == Constants.FEATURE_NOT_AVAILABLE)) {
                        mUpdater.updateHeatedSeat(status);
                    } else if (getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.LEFT
                            && (mFlHeatedFaultSts != Constants.COMFORT_FAULT_NOT_PRESENT
                            || mHeatedSeatWorkingSts != Constants.CLIMATE_SEAT_FEATURE_WORKING)) {
                        mUpdater.updateHeatedSeat(INITIAL_VISIBILITY_UPDATE);
                    }  else {
                        TraceLog.log(TAG, "Seat zone not supported");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                    if ((getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.RIGHT
                            && mFrHeatedFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mHeatedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING)
                            || (status == Constants.FEATURE_NOT_AVAILABLE)) {
                        mUpdater.updateHeatedSeat(status);
                    } else if (getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.RIGHT
                            && (mFrHeatedFaultSts != Constants.COMFORT_FAULT_NOT_PRESENT
                            || mHeatedSeatWorkingSts != Constants.CLIMATE_SEAT_FEATURE_WORKING)) {
                        mUpdater.updateHeatedSeat(INITIAL_VISIBILITY_UPDATE);
                    }  else {
                        TraceLog.log(TAG, "Seat zone not supported");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                    if ((getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.LEFT
                            && mFlVentedFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mVentedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING)
                            || (status == Constants.FEATURE_NOT_AVAILABLE)) {
                        mUpdater.updateVentedSeat(status);
                    } else if (getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.LEFT
                            && (mFlVentedFaultSts != Constants.COMFORT_FAULT_NOT_PRESENT
                            || mVentedSeatWorkingSts != Constants.CLIMATE_SEAT_FEATURE_WORKING)) {
                        mUpdater.updateVentedSeat(INITIAL_VISIBILITY_UPDATE);
                    } else {
                        TraceLog.log(TAG, "Seat zone not supported");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                    if ((getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.RIGHT
                            && mFrVentedFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mVentedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING)
                            || (status == Constants.FEATURE_NOT_AVAILABLE)) {
                        mUpdater.updateVentedSeat(status);
                    } else if (getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.RIGHT
                            && (mFrVentedFaultSts != Constants.COMFORT_FAULT_NOT_PRESENT
                            || mVentedSeatWorkingSts != Constants.CLIMATE_SEAT_FEATURE_WORKING)) {
                        mUpdater.updateVentedSeat(INITIAL_VISIBILITY_UPDATE);
                    } else {
                        TraceLog.log(TAG, "Seat zone not supported");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS:
                    if (mHeatedSeatWorkingSts != status) {
                        mHeatedSeatWorkingSts = status;
                        mUpdater.heatedSeatWorkingStatus(status);
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS:
                    if (mVentedSeatWorkingSts != status) {
                        mVentedSeatWorkingSts = status;
                        mUpdater.ventedSeatWorkingStatus(status);
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_LEFT_VENTED_SEAT_ERROR_STATUS:
                    if (getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.LEFT
                            && mVentedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mFlVentedFaultSts = status;
                        mUpdater.ventedSeatFailStatus(status);
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS:
                    if (getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.RIGHT
                            && mVentedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mFrVentedFaultSts = status;
                        mUpdater.ventedSeatFailStatus(status);
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_LEFT_HEATED_SEAT_ERROR_STATUS:
                    if (getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.LEFT
                            && mHeatedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mFlHeatedFaultSts = status;
                        mUpdater.heatedSeatFailStatus(status);
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS:
                    if (getDriverSeatZone() != ComfortSeatInterfaceConstants.SeatZone.RIGHT
                            && mHeatedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mFrHeatedFaultSts = status;
                        mUpdater.heatedSeatFailStatus(status);
                    }
                    break;

                default:
                    //do nothing
                    break;
            }
        }
    }

    /**
     * @brief Method to get the driver seat zone.
     * @return integer position of the driver seat.
     */
    private int getDriverSeatZone() {
        return ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData();
    }
}


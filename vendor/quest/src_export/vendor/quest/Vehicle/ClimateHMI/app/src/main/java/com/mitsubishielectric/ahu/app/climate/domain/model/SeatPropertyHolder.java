/**
 * @file SeatPropertyHolder.java
 * @brief SeatPropertyHolder class keep all the climate seat properties and broadcast the changes
 *        to all observer classes
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to update property of the seat features and update the value when data change to
 *        that property.
 */
class SeatPropertyHolder {

    /**
     * Instance for the SeatProperty holder class.
     */
    private static SeatPropertyHolder sSeatPropertyHolder;

    /**
     * Climate seat service property constant.
     */
    private ClimateProperty mClimateSeatService;

    /**
     * Heated seat.
     */
    private ClimateProperty mDriverSeatZone;

    /**
     * Heated seat.
     */
    private ClimateProperty mDriverTempZone;

    /**
     * Heated seat.
     */
    private ClimateProperty mLeftHeatedSeat;

    /**
     * Left Heated seat Error.
     */
    private ClimateProperty mLeftHeatedSeatError;

    /**
     * Left Vented seat.
     */
    private ClimateProperty mLeftVentedSeat;

    /**
     * Left Vented seat error.
     */
    private ClimateProperty mLeftVentedSeatError;

    /**
     * Heated seat.
     */
    private ClimateProperty mRightHeatedSeat;

    /**
     * Right Heated seat error.
     */
    private ClimateProperty mRightHeatedSeatError;

    /**
     * Right Vented seat.
     */
    private ClimateProperty mRightVentedSeat;

    /**
     * Right Vented seat.
     */
    private ClimateProperty mRightVentedSeatError;

    /**
     * Heated Steering.
     */
    private ClimateProperty mSteering;

    /**
     * Heated Steering.
     */
    private ClimateProperty mSteeringError;

    /**
     * Heated seat working status.
     */
    private ClimateProperty mHeatedSeatWorkingStatus;

    /**
     * Vented seat working status.
     */
    private ClimateProperty mVentedWorkingStatus;

    /**
     * Heated steering working status.
     */
    private ClimateProperty mSteeringWorkingStatus;

    /**
     * Driver Heated seat status level.
     */
    private ClimateProperty mDriverHeatedSeatLevel;

    /**
     * Passenger Heated seat status level.
     */
    private ClimateProperty mPassHeatedSeatLevel;

    /**
     * Driver Vented seat status level.
     */
    private ClimateProperty mDriverVentedSeatLevel;

    /**
     * Passenger Vented seat status level.
     */
    private ClimateProperty mPassVentedSeatLevel;

    /**
     * Steering wheel status level.
     */
    private ClimateProperty mSteeringWheelLevel;

    /**
     * @breif Method to update the status update completed.
     */
    private ClimateProperty mStatusUpdateCompleted;

    /**
     * @breif Method to update the status update completed.
     */
    private ClimateProperty mDriverDistractionStatusType1;

    /**
     * @breif Method to update the status update completed.
     */
    private ClimateProperty mDriverDistractionStatusType3;

    /**
     * @breif Method to update the status update completed.
     */
    private ClimateProperty mDriverDistractionStatusType4;

    /**
     * @breif Method to update the status update completed.
     */
    private ClimateProperty mBackButtonPressed;

    /**
     * @breif Method to update the status update completed.
     */
    private ClimateProperty mScreenOff;

    /**
     * @brief Default constant.
     */
    private SeatPropertyHolder() {

        mClimateSeatService = new ClimateProperty(Constants.CLIMATE_SEAT_SERVICE_INITIALIZED);
        mDriverSeatZone = new ClimateProperty(Constants.CLIMATE_DRIVER_SEAT_ZONE);
        mDriverTempZone = new ClimateProperty(Constants.CLIMATE_DRIVER_TEMP_ZONE);
        mStatusUpdateCompleted = new ClimateProperty(Constants.COMFORT_FEATURE_UPDATED);

        mLeftHeatedSeat = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);
        mLeftHeatedSeatError = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);

        mRightHeatedSeat = new ClimateProperty(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                .FRONT_RIGHT_HEATED_SEAT);
        mRightHeatedSeatError = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);

        mLeftVentedSeat = new ClimateProperty(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                .FRONT_LEFT_VENTED_SEAT);
        mLeftVentedSeatError = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);

        mRightVentedSeat = new ClimateProperty(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                .FRONT_RIGHT_VENTED_SEAT);
        mRightVentedSeatError = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);

        mSteering = new ClimateProperty(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                .HEATED_STEERING_WHEEL);
        mSteeringError = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS);

        mHeatedSeatWorkingStatus = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS);
        mVentedWorkingStatus = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS);
        mSteeringWorkingStatus = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS);

        /*
         * Local instance for the seat option level.*/
        mDriverHeatedSeatLevel = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS);
        mDriverVentedSeatLevel = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS);
        mPassHeatedSeatLevel = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS);
        mPassVentedSeatLevel = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS);
        mSteeringWheelLevel = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS);
        mDriverDistractionStatusType1 = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1);
        mDriverDistractionStatusType3 = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3);
        mDriverDistractionStatusType4 = new ClimateProperty(ComfortSeatInterfaceConstants
                .ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4);

        mBackButtonPressed = new ClimateProperty(Constants.EXTERNAL_BACK_KEY_PRESS);

        mScreenOff = new ClimateProperty((ComfortSeatInterfaceConstants.SCREEN_OFF));
    }

    /**
     * @brief Method to provide instance of SeatPropertyHolder class.
     * @return Instance of current class.
     */
    static SeatPropertyHolder getInstance() {
        synchronized (SeatPropertyHolder.class) {
            if (sSeatPropertyHolder == null) {
                sSeatPropertyHolder = new SeatPropertyHolder();
            }
            return sSeatPropertyHolder;
        }
    }

    /**
     * @brief Method will be accessed by getObservable() methods.
     * @param propertyType climate property type.
     * @return Climate Seat Property object.
     */
    ClimateProperty getClimateSeatProperty(int propertyType) {
        TraceLog.entryLog();
        ClimateProperty property = null;
        TraceLog.log(Log.WARN, TAG, "getClimateSeatProperty propertyType ." + propertyType);
        switch (propertyType) {

            case Constants.CLIMATE_SEAT_SERVICE_INITIALIZED:
                property = mClimateSeatService;
                break;

            case Constants.CLIMATE_DRIVER_SEAT_ZONE:
                property = mDriverSeatZone;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                property = mLeftHeatedSeat;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS:
                property = mLeftHeatedSeatError;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                property = mRightHeatedSeat;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS:
                property = mRightHeatedSeatError;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                property = mLeftVentedSeat;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS:
                property = mLeftVentedSeatError;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                property = mRightVentedSeat;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS:
                property = mRightVentedSeatError;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                property = mSteering;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS:
                property = mSteeringError;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS:
                property = mHeatedSeatWorkingStatus;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS:
                property = mVentedWorkingStatus;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS:
                property = mSteeringWorkingStatus;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS:
                property = mDriverHeatedSeatLevel;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS:
                property = mDriverVentedSeatLevel;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS:
                property = mPassHeatedSeatLevel;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS:
                property = mPassVentedSeatLevel;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS:
                property = mSteeringWheelLevel;
                break;

            case Constants.EXTERNAL_BACK_KEY_PRESS:
                property = mBackButtonPressed;
                break;

            case ComfortSeatInterfaceConstants.SCREEN_OFF:
                property = mScreenOff;
                break;

            case Constants.COMFORT_FEATURE_UPDATED:
                property = mStatusUpdateCompleted;
                break;

            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1:
                property = mDriverDistractionStatusType1;
                break;

            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3:
                property = mDriverDistractionStatusType3;
                break;

            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4:
                property = mDriverDistractionStatusType4;
                break;
            case Constants.CLIMATE_DRIVER_TEMP_ZONE:
                property = mDriverTempZone;
                break;

            default:
                TraceLog.log(Log.WARN, TAG, ">>> Observer Not Supported ." + propertyType);
                break;
        }
        TraceLog.exitLog();
        return property;
    }
}

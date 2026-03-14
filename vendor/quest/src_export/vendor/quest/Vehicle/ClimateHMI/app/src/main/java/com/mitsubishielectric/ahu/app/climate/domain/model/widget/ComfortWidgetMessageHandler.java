/**
 * @file       ComfortWidgetMessageHandler.java
 * @brief      ComfortWidgetMessageHandler class manage the communication between the  service api and model..
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the communication between the service and model class.
 */
public class ComfortWidgetMessageHandler  extends Handler {

    /**
     * Instance comfort base instance notifier.
     */
    private IComfortWidgetDetailsModelNotifier mPresenterInstance;

    /**
     * Variable to store heated seat working status.
     */
    private int mHeatedSeatWorkingSts = Constants.CLIMATE_SEAT_FEATURE_WORKING;

    /**
     * Variable to store vented seat working status.
     */
    private int mVentedSeatWorkingSts = Constants.CLIMATE_SEAT_FEATURE_WORKING;

    /**
     * Variable to store heated steering working status.
     */
    private int mHeatedSteeringWorkingSts = Constants.CLIMATE_SEAT_FEATURE_WORKING;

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
     * Variable to store heated steering working status.
     */
    private int mHeatedSteeringFaultSts = Constants.COMFORT_FAULT_NOT_PRESENT;

    /**
     * @brief Parameterized constructor for Front Model handler.
     * @param presenter Object of IClimateFrontModelNotify interface.
     */
    ComfortWidgetMessageHandler(IComfortWidgetDetailsModelNotifier presenter) {
        mPresenterInstance = presenter;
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
        TraceLog.log(Log.INFO, Constants.TAG, " handleMessage called propertyType: "
                + propertyType + "status: " + status);
        if (mPresenterInstance != null) {

            switch (propertyType) {

                case Constants.CLIMATE_DRIVER_SEAT_ZONE:
                    mPresenterInstance.onDriverSeatZoneChange();
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                    if (mFlHeatedFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mHeatedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            mPresenterInstance.onUpdateDriverHeatedSeat(status);
                        } else {
                            mPresenterInstance.onUpdatePassengerHeatedSeat(status);
                        }
                    } else if (status != Constants.FEATURE_NOT_AVAILABLE) {
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            mPresenterInstance.showDriverHeatedSeat();
                        } else {
                            mPresenterInstance.showPassengerHeatedSeat();
                        }
                    } else {
                        TraceLog.log(Log.DEBUG, Constants.TAG, "Front Left Heated Seat");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                    if (mFrHeatedFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mHeatedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                            mPresenterInstance.onUpdateDriverHeatedSeat(status);
                        } else {
                            mPresenterInstance.onUpdatePassengerHeatedSeat(status);
                        }
                    } else if (status != Constants.FEATURE_NOT_AVAILABLE) {
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                            mPresenterInstance.showDriverHeatedSeat();
                        } else {
                            mPresenterInstance.showPassengerHeatedSeat();
                        }
                    }  else {
                        TraceLog.log(Log.DEBUG, Constants.TAG, "Front Right Heated Seat");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                    if (mFlVentedFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mVentedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            mPresenterInstance.onUpdateDriverVentedSeat(status);
                        } else {
                            mPresenterInstance.onUpdatePassengerVentedSeat(status);
                        }
                    } else if (status != Constants.FEATURE_NOT_AVAILABLE) {
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            mPresenterInstance.showDriverVentedSeat();
                        } else {
                            mPresenterInstance.showPassengerVentedSeat();
                        }
                    }  else {
                        TraceLog.log(Log.DEBUG, Constants.TAG, "Front Left Vented Seat");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                    if (mFrVentedFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mVentedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                            mPresenterInstance.onUpdateDriverVentedSeat(status);
                        } else {
                            mPresenterInstance.onUpdatePassengerVentedSeat(status);
                        }
                    } else if (status != Constants.FEATURE_NOT_AVAILABLE) {
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                            mPresenterInstance.showDriverVentedSeat();
                        } else {
                            mPresenterInstance.showPassengerVentedSeat();
                        }
                    } else {
                        TraceLog.log(Log.DEBUG, Constants.TAG, "Front Right Vented Seat");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                    if (mHeatedSteeringFaultSts == Constants.COMFORT_FAULT_NOT_PRESENT
                            && mHeatedSteeringWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mPresenterInstance.onUpdateHeatedWheal(status);
                    } else if (status != Constants.FEATURE_NOT_AVAILABLE) {
                        mPresenterInstance.showHeatedWheal();
                    } else {
                        TraceLog.log(Log.DEBUG, Constants.TAG, "Heated Steering Wheel");
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS:
                    if (mHeatedSeatWorkingSts != status) {
                        mHeatedSeatWorkingSts = status;
                        mPresenterInstance.onHeatedSeatWorkingStatus(status);
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS:
                    if (mVentedSeatWorkingSts != status) {
                        mVentedSeatWorkingSts = status;
                        mPresenterInstance.onVentedSeatWorkingStatus(status);
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .HEATED_STEERING_WHEEL_WORKING_STATUS:
                    if (mHeatedSteeringWorkingSts != status) {
                        mHeatedSteeringWorkingSts = status;
                        mPresenterInstance.onSteeringWorkingStatus(status);
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_LEFT_VENTED_SEAT_ERROR_STATUS:
                    if (mVentedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mFlVentedFaultSts = status;
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            mPresenterInstance.ventedDrvSeatFailStatus(status);
                        } else {
                            mPresenterInstance.ventedPsgSeatFailStatus(status);
                        }
                    }

                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS:
                    if (mVentedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mFrVentedFaultSts = status;
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                            mPresenterInstance.ventedDrvSeatFailStatus(status);
                        } else {
                            mPresenterInstance.ventedPsgSeatFailStatus(status);
                        }
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_LEFT_HEATED_SEAT_ERROR_STATUS:
                    if (mHeatedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mFlHeatedFaultSts = status;
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            mPresenterInstance.heatedDrvSeatFailStatus(status);
                        } else {
                            mPresenterInstance.heatedPsgSeatFailStatus(status);
                        }
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS:
                    if (mHeatedSeatWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mFrHeatedFaultSts = status;
                        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                            mPresenterInstance.heatedDrvSeatFailStatus(status);
                        } else {
                            mPresenterInstance.heatedPsgSeatFailStatus(status);
                        }
                    }
                    break;

                case ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .HEATED_STEERING_ERROR_STATUS:
                    if (mHeatedSteeringWorkingSts == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                        mPresenterInstance.heatedSteeringWheelFailStatus(status);
                        mHeatedSteeringFaultSts = status;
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


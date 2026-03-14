/**
 * @file ComfortServiceInitialState.java
 * @brief ComfortServiceInitialState class to collect all the initial state of the all attribute.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suvindas E.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortFeature;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @breif Class to collect all the initial data.
 */
public class ComfortServiceInitialState implements  IComfortServiceInitialState {

    /**
     * Class instance.
     */
    private static final ComfortServiceInitialState COMFORT_SERVICE_INITIAL_STATE =
            new ComfortServiceInitialState();

    /**
     * Variable to store the instance of the IHvacServiceInterface.
     */
    private IComfortSeatServiceInterface mServiceInterface;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

    /**
     * Default constructor.
     */
    private ComfortServiceInitialState() {
    }

    /**
     * @breif Class to get the instance of the class.
     * @return Instance of the class.
     */
    public static ComfortServiceInitialState getInstance() {
        return COMFORT_SERVICE_INITIAL_STATE;
    }

    /**
     * @breif Method to set the comfort interface.
     * @param serviceInterface Interface instance.
     */
    public void setComfortServiceInterface(IComfortSeatServiceInterface serviceInterface) {
        TraceLog.entryLog();
        mServiceInterface  = serviceInterface;
        TraceLog.exitLog();
    }

    /**
     * @breif Method to collect the initial available status of the
     *       feature.
     */
    @Override
    public void updateAvailabilityState() throws RemoteException {

        if (mServiceInterface != null) {
            List<ComfortFeature> mAvailableList = mServiceInterface.getComfortFeaturesAvailability();
            for (ComfortFeature item : mAvailableList) {
                ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                        .getSeatObservable(item.getFeatureKind());
                if (climateProperty != null) {
                    int property = climateProperty.getPropertyType();
                    boolean availability = item.getAvailabilityStatus();
                    climateProperty.setAvailability(availability);
                    TraceLog.log(Log.INFO, Constants.TAG, "updateAvailabilityState-FeatureId :"
                            + property + "isAVailable :" + availability);
                    mLogUtility.info(Constants.LOG_CLIMATE_HMI_SERVICE_INITIAL_STATE_UPDATE_AVAILABILITY_STATUS,
                            "updateAvailabilityState-FeatureId :" + property + "isAVailable :" + availability);
                }
            }
        } else {
            TraceLog.log(TAG, "Service interface instance is not initialize.");
        }
    }

    /**
     * @breif Method to update the current state of the feature.
     * @param propertyList Property list.
     */
    @Override
    public void updateCurrentState(List<ClimateProperty> propertyList) throws RemoteException {
        if (propertyList != null) {
            for (ClimateProperty property : propertyList) {
                if (property != null) {
                    updateStatus(property);
                }
            }
        } else {
            TraceLog.log(TAG, "Given property list is Null");
        }
    }

    /**
     * @breif Method to update the current status of the each property.
     * @param property Property details.
     */
    private void updateStatus(ClimateProperty property) throws RemoteException {
        int featureId = property.getPropertyType();
        boolean isAvailable = property.getAvailability();
        TraceLog.log(Log.INFO, Constants.TAG, "updateStatus-FeatureId :" + featureId
                + "isAVailable :" + isAvailable);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_SERVICE_INITIAL_STATE_UPDATE_STATUS,
                "updateStatus-FeatureId :" + featureId + "isAVailable :" + isAvailable);
        int status;
        switch (featureId) {
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                if (isAvailable) {
                    status = mServiceInterface.getHeatedSeatStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);
                    updateHeatedSeatStatus(featureId);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                if (isAvailable) {
                    status = mServiceInterface.getHeatedSeatStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT);
                    updateHeatedSeatStatus(featureId);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                if (isAvailable) {
                    status = mServiceInterface.getHeatedSeatStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
                    updateVentedSeatStatus(featureId);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                if (isAvailable) {
                    status = mServiceInterface.getHeatedSeatStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT);
                    updateVentedSeatStatus(featureId);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                if (isAvailable) {
                    status = mServiceInterface.getHeatedSeatStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
                    updateHeatedWheelStatus();
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case Constants.COMFORT_FEATURE_UPDATED:
                property.setData(Constants.COMFORT_STATUS_UPDATE_COMPLETED);
                break;

            default:
                TraceLog.log(Log.WARN, TAG, ">>> Observer Not Supported ."
                        + " FEature id : " + featureId + "Status : " + isAvailable);
                break;
        }
    }

    /**
     * @breif Method to load the heated seat status details feature.
     * @param id feature id.
     * @throws RemoteException Remote exception on data change.
     */
    private void updateHeatedSeatStatus(int id) throws RemoteException {
        int levels = mServiceInterface.getHeatedSeatLevels(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS)
                .setData(levels, true);
        TraceLog.log(TAG, "updateHeatedSeatStatus driver levels : " + levels + " id : " + id);
        levels = mServiceInterface.getHeatedSeatLevels(ComfortSeatInterfaceConstants.SeatPosition.PASS);
        ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS)
                .setData(levels, true);
        TraceLog.log(TAG, "updateHeatedSeatStatus pass levels : " + levels + " id : " + id);

        int status;
        if (mServiceInterface.getHeatedSeatWorkingCondition()) {
            status = Constants.CLIMATE_SEAT_FEATURE_WORKING;
        } else {
            status = Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING;
        }

        TraceLog.log(TAG, "updateHeatedSeatStatus working condition status : " + status);

        ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS).setData(status, true);

        if (id == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
            int errorStatus = mServiceInterface
                    .getHeatedSeatErrorStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
            ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS).setData(errorStatus, true);

        } else if (id  == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT) {

            int errorStatus = mServiceInterface
                    .getHeatedSeatErrorStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
            ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS).setData(errorStatus, true);
        }  else {
            TraceLog.log(Log.INFO, Constants.TAG, "Not a Heated Seat");
        }

    }

    /**
     * @breif Method to load the vented seat status details feature.
     * @param id feature id.
     * @throws RemoteException Remote exception on data change.
     */
    private void updateVentedSeatStatus(int id) throws RemoteException {
        int levels = mServiceInterface.getVentedSeatLevels(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS)
                .setData(levels, true);

        levels = mServiceInterface.getVentedSeatLevels(ComfortSeatInterfaceConstants.SeatPosition.PASS);
        ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS)
                .setData(levels, true);

        int status;
        if (mServiceInterface.getVentedSeatWorkingCondition()) {
            status = Constants.CLIMATE_SEAT_FEATURE_WORKING;
        } else {
            status = Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING;
        }

        ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS).setData(status, true);

        if (id == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
            int errorStatus = mServiceInterface
                    .getVentedSeatErrorStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
            ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS).setData(errorStatus, true);

        } else if (id  == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT) {

            int errorStatus = mServiceInterface
                    .getHeatedSeatErrorStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
            ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS).setData(errorStatus, true);
        }  else {
            TraceLog.log(Log.INFO, Constants.TAG, "Not a Vented Seat");
        }

    }

    /**
     * @breif Method to load the heated wheel status details feature.
     * @throws RemoteException Remote exception on data change.
     */
    private void updateHeatedWheelStatus() throws RemoteException {
        int levels = mServiceInterface.getHeatedSteeringWheelLevels();
        ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS).setData(levels, true);

        int status;
        if (mServiceInterface.getHeatedSteeringWorkingCondition()) {
            status = Constants.CLIMATE_SEAT_FEATURE_WORKING;
        } else {
            status = Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING;
        }

        ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS).setData(status, true);
        int errorStatus = mServiceInterface
                .getHeatedSteeringErrorStatus();
        ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS).setData(errorStatus, true);
    }
}

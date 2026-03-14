/**
 * @file        ClimateSeatServiceListener.java
 * @brief       ClimateSeatServiceListener class to handel message notification from the climate seat service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.FEATURE_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Listener class for the data change in between service and view.
 */
public class ClimateSeatServiceListener extends IComfortSeatServiceListener.Stub {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance  = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

    /**
     * @breif Method get called when heated status gets change.
     * @param seatZone         : seat zone.
     * @param heatedSeatStatus : heated seat status.
     * @throws RemoteException Exception
     */
    @Override
    public void notifyHeatedSeatStatus(int seatZone, int heatedSeatStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, TAG, "Update driver heated seatZone : " + seatZone + ", heatedSeatStatus :"
                + heatedSeatStatus);
        notifyStatus(seatZone, heatedSeatStatus);
        TraceLog.entryLog();

    }

    /**
     * @breif Method get called when heated seat properties gets error.
     * @param seatZone : seat zone.
     * @param errorStatus : Error status.
     * @throws RemoteException Exception
     */
    @Override
    public void notifyHeatedSeatErrorStatus(int seatZone, int errorStatus) throws RemoteException {
        TraceLog.entryLog();
        notifyStatus(seatZone, errorStatus);
        TraceLog.entryLog();
    }

    /**
     * @breif Method get called when heated seat properties working status changed.
     * @param workingStatus working or not working status.
     * @throws RemoteException Exception
     */
    @Override
    public void notifyHeatedSeatWorkingCondition(boolean workingStatus) throws RemoteException {
        TraceLog.entryLog();
        int status;
        mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT,
                "notifyHeatedSeatWorkingCondition HMI Working Condition  "
                        + workingStatus);
        if (workingStatus) {
            status = Constants.CLIMATE_SEAT_FEATURE_WORKING;
        } else {
            status = Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING;
        }
        notifyStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS, status);
        TraceLog.entryLog();
    }

    /**
     * @breif Method get called when Vented status gets change.
     * @param seatZone : seat zone.
     * @param ventedSeatStatus : vented seat status.
     * @throws RemoteException Exception
     */
    @Override
    public void notifyVentedSeatStatus(int seatZone, int ventedSeatStatus) throws RemoteException {
        TraceLog.entryLog();
        notifyStatus(seatZone, ventedSeatStatus);
        TraceLog.entryLog();
    }

    /**
     * @breif Method get called when Vented seat properties gets error.
     * @param seatZone : seat zone.
     * @param errorStatus : vented seat error status.
     * @throws RemoteException Exception
     */
    @Override
    public void notifyVentedSeatErrorStatus(int seatZone, int errorStatus) throws RemoteException {
        TraceLog.entryLog();
        notifyStatus(seatZone, errorStatus);
        TraceLog.entryLog();
    }

    /**
     * @breif Method get called when Vented seat properties working status changed.
     * @param workingStatus working or not working status.
     * @throws RemoteException Exception
     */
    @Override
    public void notifyVentedSeatWorkingCondition(boolean workingStatus) throws RemoteException {
        TraceLog.entryLog();
        int status;
        mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT,
                "notifyVentedSeatWorkingCondition HMI Working Condition  "
                        + workingStatus);
        if (workingStatus) {
            status = Constants.CLIMATE_SEAT_FEATURE_WORKING;
        } else {
            status = Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING;
        }
        notifyStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS, status);
        TraceLog.entryLog();
    }

    /**
     * @breif Method gets called when steering heat level got changed.
     * @param heatedSteeringStatus : heated steering status.
     * @throws RemoteException Exception.
     */
    @Override
    public void notifyHeatedSteeringStatus(int heatedSteeringStatus) throws RemoteException {
        TraceLog.entryLog();
        notifyStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                heatedSteeringStatus);
        TraceLog.entryLog();
    }

    /**
     * @breif Method gets called when steering heat properties got error.
     * @param errorStatus : heated steering error status.
     * @throws RemoteException Exception.
     */
    @Override
    public void notifyHeatedSteeringErrorStatus(int errorStatus) throws RemoteException {
        TraceLog.entryLog();
        notifyStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS, errorStatus);
        TraceLog.entryLog();
    }

    /**
     * @breif Method get called when heated steering properties working status changed.
     * @param workingStatus working or not working status.
     * @throws RemoteException Exception
     */
    @Override
    public void notifyHeatedSteeringWorkingCondition(boolean workingStatus) throws RemoteException {
        TraceLog.entryLog();
        int status;
        mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT,
                "notifyHeatedSteeringWorkingCondition HMI Working Condition  "
                        + workingStatus);
        if (workingStatus) {
            status = Constants.CLIMATE_SEAT_FEATURE_WORKING;
        } else {
            status = Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING;
        }
        notifyStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS, status);
        TraceLog.entryLog();
    }

    /**
     * @breif Method get called when heated steering properties working status changed.
     * @param kind working or not working status.
     * @param state working or not working status.
     * @throws RemoteException Exception
     */
    @Override
    public void notifyScreenOff(int kind, int state) throws RemoteException {
        TraceLog.entryLog();
        notifyStatus(kind, state);
        TraceLog.entryLog();
    }

    /**
     * @breif Method gets called when steering heat properties got error.
     * @param judgementType : judgementType.
     * @param value : value.
     * @throws RemoteException Exception.
     */
    @Override
    public void notifyDriverDistractionStatus(int judgementType, int value) throws RemoteException {
        TraceLog.entryLog();
        notifyDistractionStatus(judgementType, value);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to update Climate Property pool according to the given propertyType with
     *        corresponding value.
     * @param propertyType Type of Climate property
     * @param status Status of the property
     */
    private void notifyStatus(int propertyType, int status) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "Status notifying for "
                + propertyType + "For the status : " + status);
        ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                .getSeatObservable(propertyType);
        if (climateProperty != null && propertyType == ComfortSeatInterfaceConstants.SCREEN_OFF) {
            climateProperty.setData(status);
        } else {
            if (climateProperty != null) {
                if (!climateProperty.getAvailability()) {
                    status = FEATURE_NOT_AVAILABLE;
                }
                climateProperty.setData(status);
            } else {
                TraceLog.log(TAG, "Climate Service Property Not Found");
            }
        }
    }

    /**
     * @brief Method to update Climate Property pool according to the given propertyType with
     *        corresponding value.
     * @param propertyType Type of Climate property
     * @param status Status of the property
     */
    private void notifyDistractionStatus(int propertyType, int status) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "Status notifying for "
                + propertyType + "For the status : " + status);
        ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                .getSeatObservable(propertyType);
        if (climateProperty != null) {
            climateProperty.setData(status);
        } else {
            TraceLog.log(TAG, "Climate Service Property Not Found");
        }
    }

}

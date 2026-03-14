/**
 * @file HvacServiceListener.java
 * @brief HvacServiceListener class provides interface to provide listener with Climate service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.FEATURE_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief HvacService interface listener to update the data.
 */
public class HvacServiceListener extends IHvacServiceListener.Stub {

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

    /**
     * Instance of working status
     */
    private boolean mIsWorkingStatus = false;


    /**
     * Instance of Util.
     */
    private IUtil mUtil = Util.getInstance();

    /**
     * @brief Method to update the Air condition.
     * @param  airCondType Air Condition type.
     * @param airCondStatus  Value of the status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyAirCondStatus(int airCondType, int airCondStatus) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_AC_STATUS);
        TraceLog.log(Log.INFO, TAG, "notifyAirCondStatus:" + airCondStatus);
        updateAirCondStatus(airCondType, airCondStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the Auto temp status.
     * @param  autoTempContZone Auto Temperature zone.
     * @param autoTempContStatus value of the status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyAutoTempContStatus(int autoTempContZone, int autoTempContStatus)
            throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_AUTO);
        TraceLog.log(Log.INFO, TAG, "notifyAutoTempContStatus:" + autoTempContStatus);
        updateAutoTempContStatus(autoTempContZone, autoTempContStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the Deforest status.
     * @param  defrostType Defrost Type.
     * @param defrostStatus value of the status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyDefrostStatus(int defrostType, int defrostStatus) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_DEFROST_STATUS);
        TraceLog.log(Log.INFO, TAG, "notifyDefrostStatus:" + defrostStatus);
        updateDefrostStatus(defrostType, defrostStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Sysnc status.
     * @param  syncStatus Sync status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifySyncStatus(int syncStatus) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_SYNC);
        TraceLog.log(Log.INFO, TAG, "notifySyncStatus:" + syncStatus);
        updateSyncStatus(syncStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the HVAC power status.
     * @param  hvacPowerZone HVAC Power Zone.
     * @param hvacPowerStatus  value of the HVAC Power status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyHvacPowerStatus(int hvacPowerZone, int hvacPowerStatus)
            throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_POWER_STATUS, "hvacPowerStatus:"
                + hvacPowerStatus + "hvacPowerZone" + hvacPowerZone);
        TraceLog.log(Log.INFO, TAG, "notifyHvacPowerStatus:" + hvacPowerStatus);
        updateHvacPowerStatus(hvacPowerZone, hvacPowerStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the recirculation status.
     * @param recircStatus value of the status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyRecirculationStatus(int recircStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyRecirculationStatus:" + recircStatus);
        updateRecirculationStatus(recircStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param triModeStatus value of the status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyTriModeStatus(int triModeStatus) throws RemoteException {
        TraceLog.entryLog();
        updateTriModeStatus(triModeStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is to get the Airflow mode status.
     * @param airflowModeStatus : value of the status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyAirflowModeStatus(int airflowModeStatus) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_AIRFLOWMODE);
        TraceLog.log(Log.INFO, TAG, "notifyAirflowModeStatus:" + airflowModeStatus);
        updateAirflowModeStatus(airflowModeStatus);
        TraceLog.exitLog();
    }

    /**
     * Method to update the Airflow mode.
     * @param blowerZone Ac fan blower zone of the vehicle.
     * @param blowerFanSpeed  Fan speed.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyBlowerFanSpeed(int blowerZone, int blowerFanSpeed) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_STATUS, "notifyBlowerFanSpeed");
        TraceLog.log(Log.INFO, TAG, "notifyBlowerFanSpeed:" + blowerFanSpeed);
        updateBlowerFanSpeed(blowerZone, blowerFanSpeed);
        TraceLog.exitLog();
    }

    /**
     * Method to update the Temperature of the Vehicle.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyRearModeStatus(int airflowModeStatus) throws RemoteException {
        TraceLog.entryLog();
        updateRearModeStatus(airflowModeStatus);
        TraceLog.exitLog();
    }

    /**
     * Method to update the Temperature of the Vehicle.
     * @param tempZone value of the Zone.
     * @param tempValue  value of the Current temp details.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyTemperature(int tempZone, TemperatureValue tempValue)
            throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_TEMPERATURE);
        updateTemperature(tempZone, tempValue);
        TraceLog.exitLog();
    }

    @Override
    public void notifyTempWorkingCondition(int tempZone, int hVacWorkingCondition)
            throws RemoteException {
        //Need to be consider.
    }

    /**
     * @brief Method to update the temp unit.
     * @param tempUnit  Temperature unit.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyTempUnit(int tempUnit) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_TEMPERATURE_UNIT);
        log(Log.INFO, TAG, "notifyTempUnit" + tempUnit);
        updateTempUnit(tempUnit);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the rear lock.
     * @param rearLockStatus : rear lock status.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyRearLockStatus(int rearLockStatus) throws RemoteException {
        TraceLog.entryLog();
        updateRearLockStatus(rearLockStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the rear auto stat.
     * @param rearHvacAutoStat : rear auto stat.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyRearHvacAutoStat(int rearHvacAutoStat) throws RemoteException {
        TraceLog.entryLog();
        updateRearAutoStatus(rearHvacAutoStat);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the rear auto stat.
     * @throws RemoteException exception for remote access.
     */
    @Override
    public void notifyWorkingCondition(boolean workingCondition) throws RemoteException {
        TraceLog.entryLog();
        mIsWorkingStatus = workingCondition;
        TraceLog.exitLog();
    }

    /**
     * @brief  This interface to notify the feature availability complete.
     * @param status : hvac availability status.
     */
    @Override
    public void notifyHvacAvailabilityComplete(int status) throws RemoteException {
        notifyStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE, status);
    }

    /**
     * @breif Method to check and update the air condition status.
     * @param airCondType Air condition type Max or temp.
     */
    private void updateAirCondStatus(int airCondType, int airCondStatus) {
        notifyStatus(airCondType, airCondStatus);
    }

    /**
     * @breif Method to update Auto temp button status.
     * @param  autoTempContZone Auto Temperature zone.
     * @param autoTempContStatus value of the status.
     */
    private void updateAutoTempContStatus(int autoTempContZone, int autoTempContStatus) {
        notifyStatus(autoTempContZone, autoTempContStatus);
    }

    /**
     * @breif Method to update the defrost status.
     * @param  defrostType Defrost Type.
     * @param defrostStatus value of the status.
     */
    private void updateDefrostStatus(int defrostType, int defrostStatus) {
        notifyStatus(defrostType, defrostStatus);
    }

    /**
     * @brief Method to update the Sysnc status.
     * @param  syncStatus Sync status.
     */
    private void updateSyncStatus(int syncStatus) {
        notifyStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC, syncStatus);
        notifyStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC, syncStatus);
    }

    /**
     * @brief Method to update the HVAC power status.
     * @param hvacPowerZone HVAC Power Zone.
     * @param hvacPowerStatus value of the HVAC Power status.
     */
    private void updateHvacPowerStatus(int hvacPowerZone, int hvacPowerStatus)
            throws RemoteException {
        notifyStatus(hvacPowerZone, hvacPowerStatus);
    }

    /**
     * @breif Method to update the recirculation status of vehicle.
     * @param recircStatus value of the status.
     */
    private void updateRecirculationStatus(int recircStatus) {
        notifyStatus(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION, recircStatus);
    }

    /**
     * @breif Method to update the rear lockStatus status of vehicle.
     * @param lockStatus value of the lockStatus.
     */
    private void updateRearLockStatus(int lockStatus) {
        notifyStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK, lockStatus);
    }

    /**
     * @breif Method to update the rear RearAuto status of vehicle.
     * @param status value of the RearAuto.
     */
    private void updateRearAutoStatus(int status) {
        notifyStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE, status);
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param triModeStatus value of the status.
     */
    private void updateTriModeStatus(int triModeStatus) {
        notifyStatus(HvacServiceInterfaceConstants
                .FeatureKind.TRI_MODE, triModeStatus);
        updateAlternateTriMode(triModeStatus);
    }

    /**
     * @breif Method to update the tri mode details.
     * @param triModeStatus Current mode status.
     */
    private void updateTriMode(int triModeStatus) {
        if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.DEFROST) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_ON);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.MIX) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.FLOOR) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.BILVI) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.PANEL) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_ON);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.HILVI) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_ON);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);
        } else {
            TraceLog.log(Log.INFO, Constants.TAG,
                    triModeStatus + "UnHandled Button status");
        }
    }

    /**
     * @breif Method to update the alternate tri- mode view
     * @param triModeStatus Current mode status.
     */
    private void updateAlternateTriMode(int triModeStatus) {
        if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.DEFROST) {

            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_ON);

        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.MIX) {

            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_ON);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.FLOOR) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);

        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.BILVI) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_ON);

        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.PANEL) {

            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_ON);

        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.HILVI) {

            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_ON);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_ON);

        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL) {

            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_ON);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, Constants.ButtonStatus.STATUS_ON);

        } else {
            TraceLog.log(Log.INFO, Constants.TAG,
                    triModeStatus + "UnHandled Button status");
        }
    }

    /**
     * @brief Method is to get the rear mode status.
     * @param rearModeStatus value of the status.
     */
    private void updateRearModeStatus(int rearModeStatus) {
        TraceLog.log(Log.INFO, Constants.TAG, "Rear mode status : " + rearModeStatus);
        mLogUtility.info(Constants.LOG_COMFORT_HVAC_SERVICE_LISTENER, "Rear mode status : " + rearModeStatus);
        if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.FLR_MD) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_BILVL, Constants.ButtonStatus.STATUS_OFF);
        } else if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.PNL_MD) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_PANEL, Constants.ButtonStatus.STATUS_ON);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_BILVL, Constants.ButtonStatus.STATUS_OFF);
        } else if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.BI_LVL_MD) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_BILVL, Constants.ButtonStatus.STATUS_ON);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
        } else {
            TraceLog.log(Log.INFO, Constants.TAG,
                    rearModeStatus + "UnHandled rearModeStatus status");
        }
        notifyStatus(HvacServiceInterfaceConstants
                .FeatureKind.REAR_MODE, rearModeStatus);
    }

    /**
     * @brief Method is to get the airflow mode status.
     * @param airFlowModeStatus value of the status.
     */
    private void updateAirflowModeStatus(int airFlowModeStatus) {
        mLogUtility.info(Constants.LOG_HVAC_LISTENER_UPDATEAIRFLOW, airFlowModeStatus);
        if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.PANEL) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_OFF);

            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL, Constants.ButtonStatus.STATUS_ON);

        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.FLOOR) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_FLOOR, Constants.ButtonStatus.STATUS_ON);

        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.BILVI) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI, Constants.ButtonStatus.STATUS_ON);

        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.MIX) {
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX, Constants.ButtonStatus.STATUS_ON);

        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.DEFROST) {
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_PANEL, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_FLOOR, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_BILVI, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_MIX, Constants.ButtonStatus.STATUS_OFF);
            notifyStatus(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_WINDSHIELD, Constants.ButtonStatus.STATUS_ON);

        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.SNA) {
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_FLOOR).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_WINDSHIELD).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
        } else {
            TraceLog.log(Log.INFO, Constants.TAG,
                    airFlowModeStatus + "UnHandled airflow status");
        }

        notifyStatus(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE, airFlowModeStatus);
    }

    /**
     * Method to update the Airflow mode of Vehicle.
     * @param blowerZone Ac fan blower zone of the vehicle.
     * @param blowerFanSpeed Fan speed.
     */
    private void updateBlowerFanSpeed(int blowerZone, int blowerFanSpeed) {
        notifyStatus(blowerZone, blowerFanSpeed);
    }

    /**
     * @brteif Method to update the temp of Vehcile.
     * @param tempZone Temp zone Front or Rear.
     * @param tempValue Temp value.
     */
    private void updateTemperature(int tempZone, TemperatureValue tempValue) {
        TraceLog.entryLog();
        if (tempValue != null) {
            if (tempZone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                notifyStatus(HvacServiceInterfaceConstants.FeatureKind.VALID_DRV_TEMP, tempValue.getValidTemp());
            } else if (tempZone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                notifyStatus(HvacServiceInterfaceConstants.FeatureKind.VALID_PSG_TEMP, tempValue.getValidTemp());
            } else if (tempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE
                    || tempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL) {
                notifyStatus(HvacServiceInterfaceConstants.FeatureKind.VALID_REAR_LEFT_TEMP, tempValue.getValidTemp());
            } else {
                notifyStatus(HvacServiceInterfaceConstants.FeatureKind.VALID_REAR_RIGHT_TEMP, tempValue.getValidTemp());
            }
        }

        notifyStatus(tempZone, Util.getInstance().getTempIndex(tempZone, tempValue));
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE,
                "updateTemperature" + tempZone + "TempValue" + tempValue);
        TraceLog.log(Log.INFO, TAG, "updateTemperature" + tempZone + "TempValue" + tempValue);
    }

    /**
     * @brief Method to update the temp unit.
     * @param tempUnit Temperature unit.
     */
    private void updateTempUnit(int tempUnit) {
        entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE_UNIT, "updateTempUnit" + tempUnit);
        ClimateProperty mTempUit = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT);
        log(Log.INFO, TAG, "updateTempUnit" + tempUnit);
        if (mTempUit.getData() != tempUnit) {

            notifyStatus(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT, tempUnit);

            notifyStatus(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL,
                    ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                            .FeatureKind.DRIVER_TEMP_CTRL).getData());

            notifyStatus(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL,
                    ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                            .FeatureKind.PASS_TEMP_CTRL).getData());

            boolean isRearAvailable = ClimatePropertyPool.getInstance()
                    .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER).getAvailability();

            if (isRearAvailable) {
                log(Log.INFO, TAG, "isRearAvailable" + isRearAvailable);
                mLogUtility.info(Constants.LOG_COMFORT_HVAC_SERVICE_LISTENER, "isRearAvailable" + isRearAvailable);
                notifyStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL,
                        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                                .FeatureKind.REAR_LEFT_TEMP_CTRL).getData());

                notifyStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL,
                        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                                .FeatureKind.REAR_RIGHT_TEMP_CTRL).getData());

                notifyStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE,
                        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                                .FeatureKind.REAR_ZONE_TEMPERATURE).getData());
            }

        } else {
            notifyStatus(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT, tempUnit);
        }
        exitLog();
    }

    /**
     * @brief Method to update Climate Property pool according to the given propertyType with
     *        corresponding value.
     * @param propertyType Type of Climate property
     * @param status Status of the property
     */
    private void notifyStatus(int propertyType, int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Status notifying for "
                + propertyType + "For the status : " + status);
        mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_STATUS, "Status notifying for "
                + propertyType + "For the status : " + status);
        ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                .getObservable(propertyType);
        if (climateProperty != null) {
            if (!climateProperty.getAvailability()) {
                status = FEATURE_NOT_AVAILABLE;
            }
            climateProperty.setData(status);
        } else {
            TraceLog.log(Log.WARN, TAG, "Climate Service Property Not Found");
            mLogUtility.info(Constants.LOG_COMFORT_HVAC_SERVICE_LISTENER, "Climate Service Property Not Found");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check is enable or not.
     * @return Boolean value.
     */
    public boolean isIgnitionOn() {
        TraceLog.log(Log.INFO, TAG, "isIgnitionOn : " + mIsWorkingStatus);
        mLogUtility.info(Constants.LOG_COMFORT_WORKING_STATUS, mIsWorkingStatus);
        return mIsWorkingStatus;
    }
}

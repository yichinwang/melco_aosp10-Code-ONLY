/**
 * @file        ClimateRearModel.java
 * @brief       ClimateRearModel structure class for the  fragment for Climate Rear tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief Class to provide the Rear page model functionality, and handle the data update feature.
 */
public class ClimateRearModel implements IClimateRearModel, IClimatePropertyObserver {

    /**
     * Instance for the Util class.
     */
    private IUtil mUtil;

    /**
     * Instance for the Handler class.
     */
    private Handler mHandler;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Climate property denoting RearLeftTempControl mode.
     */
    private ClimateProperty mRearLeftTempControl;

    /**
     * Climate property denoting RearRightTempControl mode.
     */
    private ClimateProperty mRearRightTempControl;

    /**
     * Climate property denoting RearZoneTemperature
     */
    private ClimateProperty mRearZoneTemperature;

    /**
     * Climate property denoting RearLeftTempControl mode.
     */
    private ClimateProperty mRearHvacPower;

    /**
     * Instance of the climate mode notifier.
     */
    private IClimateRearModelNotifier mClimateRearModelNotifier;

    /**
     * Instance of the climate mode notifier.
     */
    private HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * @brief Default constructor.
     */
    public ClimateRearModel() {
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        mFeatureListData = createFeatureList();
        mUtil = Util.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mRearLeftTempControl = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL);
        mRearRightTempControl = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL);
        mRearHvacPower = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER);
        mRearZoneTemperature = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE);
    }

    /**
     * @breif Method to add the data update listener.
     * @param listener Instance listener.
     */
    @Override
    public void addModelNotifier(IClimateRearModelNotifier listener) {
        mClimateRearModelNotifier = listener;
        mHandler = new ClimateRearMessageHandler(listener);
    }

    /**
     * @brief Method to update start observer.
     */
    @Override
    public void startObserver() {
        mRearHvacPower.registerObserver(this);
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.registerObserver(this);
            }
        }
    }

    /**
     * @brief Method to get the all initial property vlaue.
     */
    @Override
    public void getAllInitialProperty() {
        mHvacServiceInterfaceManager.updatePropertyDetails(mFeatureListData);
    }

    /**
     * @brief Method to update the new sync status.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewSyncState(int pressStatus) {
        mHvacServiceInterfaceManager.updateSyncStatus(
                HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC, pressStatus);
    }

    /**
     * @brief Method to update the new sync status.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewAutoState(int pressStatus) {
        mHvacServiceInterfaceManager.updateAuto(HvacServiceInterfaceConstants
                .FeatureKind.REAR_AUTO_TEMPERATURE, pressStatus);
    }

    /**
     * @brief Method to update the new off status.
     * @param pressStatus Button press status.
     */
    @Override
    public void setRearOffState(int featureKind, int pressStatus) {
        mHvacServiceInterfaceManager.toggleClimatePower(featureKind, pressStatus);
    }

    /**
     * @brief Method to update the new lock status.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewLockStatus(int pressStatus) {
        mHvacServiceInterfaceManager.setRearLock(pressStatus);
    }

    /**
     * @brief Method to update the new Temperature dec status.
     * @param pressStatus Button press status.
     */
    @Override
    public void onDecreaseLeftTemperature(int pressStatus) {
        TraceLog.entryLog();
        try {
            if (mUtil.isPnetArchitecture()) {
                log(Log.INFO, TAG, "onDecreaseLeftTemperature" + pressStatus);
                TemperatureValue value = mUtil.getPrevTempValue(mRearZoneTemperature);
                mLogUtility.info(Constants.LOG_CLIMATE_ON_DECREASE_LEFT_TEMP,
                        " onDecreaseLeftTemperature Press Status " + pressStatus + " TemperatureValue " + value);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_ZONE_TEMPERATURE, HvacServiceInterfaceConstants
                        .FeatureKind.REAR_TEMPERATURE_DECREASE, pressStatus, value);
            } else {
                TemperatureValue value = mUtil.getPrevTempValue(mRearLeftTempControl);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_LEFT_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.REAR_TEMPERATURE_DECREASE, pressStatus, value);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_DEC, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the new Temperature inc status.
     * @param pressStatus Button press status.
     */
    @Override
    public void onIncreaseLeftTemperature(int pressStatus) {
        TraceLog.entryLog();
        try {
            if (mUtil.isPnetArchitecture()) {
                log(Log.INFO, TAG, "onIncreaseLeftTemperature" + pressStatus);
                TemperatureValue value = mUtil.getIncreaseTemp(mRearZoneTemperature);
                mLogUtility.info(Constants.LOG_CLIMATE_ON_INCREASE_LEFT_TEMP,
                        " onDecreaseLeftTemperature Press Status " + pressStatus + " TemperatureValue " + value);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_ZONE_TEMPERATURE, HvacServiceInterfaceConstants
                        .FeatureKind.REAR_TEMPERATURE_INCREASE, pressStatus, value);
            } else {
                TemperatureValue value = mUtil.getIncreaseTemp(mRearLeftTempControl);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_LEFT_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.REAR_TEMPERATURE_INCREASE, pressStatus, value);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_DEC, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the new Temperature dec status.
     * @param pressStatus Button press status.
     */
    @Override
    public void onDecreaseRightTemperature(int pressStatus) {
        try {
            log(Log.INFO, TAG, "onDecreaseRightTemperature" + pressStatus);
            TemperatureValue value = mUtil.getPrevTempValue(mRearRightTempControl);
            mLogUtility.info(Constants.LOG_CLIMATE_ON_DECREASE_RIGHT_TEMP,
                    " onDecreaseLeftTemperature Press Status " + pressStatus + " TemperatureValue " + value);
            mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_RIGHT_TEMP_CTRL, HvacServiceInterfaceConstants
                    .FeatureKind.REAR_TEMPERATURE_DECREASE, pressStatus, value);

        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_DEC, e.getMessage());
        }
    }

    /**
     * @brief Method to update the new Temperature inc status.
     * @param pressStatus Button press status.
     */
    @Override
    public void onIncreaseRightTemperature(int pressStatus) {
        try {
            log(Log.INFO, TAG, "onIncreaseRightTemperature" + pressStatus);
            TemperatureValue value = mUtil.getIncreaseTemp(mRearRightTempControl);
            mLogUtility.info(Constants.LOG_CLIMATE_ON_INCREASE_RIGHT_TEMP,
                    " onDecreaseLeftTemperature Press Status " + pressStatus + " TemperatureValue " + value);
            mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_RIGHT_TEMP_CTRL, HvacServiceInterfaceConstants
                    .FeatureKind.REAR_TEMPERATURE_INCREASE, pressStatus, value);
        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_INC, e.getMessage());
        }
    }

    /**
     * @brief Method to update the new blower status.
     * @param pressStatus Button press status.
     */
    @Override
    public void setBlowerSpeed(int buttonType, int speed, int pressStatus) {
        mHvacServiceInterfaceManager.setBlowerSpeed(HvacServiceInterfaceConstants
                .FeatureKind.REAR_BLOWER_SELECT, buttonType, speed, pressStatus);
    }

    /**
     * @brief Interface to notify select in Left Temperature.
     */
    @Override
    public void selectLeftTemperature(int progress) {
        entryLog();
        try {
            TemperatureValue value = mUtil.getSelectTemp(progress);
            log(Log.INFO, TAG, "selectLeftTemperature_Pnet" + progress);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_LEFT_TEMERATURE_PROGRESS, progress);
            if (mUtil.isPnetArchitecture()) {
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_ZONE_TEMPERATURE, HvacServiceInterfaceConstants
                        .FeatureKind.REAR_TEMPERATURE_SELECT, progress, value);
            } else {
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_LEFT_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.REAR_TEMPERATURE_SELECT, progress, value);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.error(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_INC, e.getMessage());
        }
        exitLog();
    }

    /**
     * @brief Interface to notify select in Right Temperature.
     */
    @Override
    public void selectRightTemperature(int progress) {
        try {
            TemperatureValue value = mUtil.getSelectTemp(progress);
            mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_RIGHT_TEMP_CTRL, HvacServiceInterfaceConstants
                    .FeatureKind.REAR_TEMPERATURE_SELECT, progress, value);
        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_DEC, e.getMessage());
        }
    }

    /**
     * @brief Method to update the windshield state.
     * @param pressStatus Button press status.
     */
    @Override
    public void setPanelFloorState(int pressStatus) {
        mHvacServiceInterfaceManager.setRearModePressStatus(HvacServiceInterfaceConstants
                .FeatureKind.REAR_MODE_BILVL, pressStatus);
    }

    /**
     * @brief Method to update the panel state.
     * @param pressStatus Button press status.
     */
    @Override
    public void setPanelState(int pressStatus) {
        mHvacServiceInterfaceManager.setRearModePressStatus(HvacServiceInterfaceConstants
                .FeatureKind.REAR_MODE_PANEL, pressStatus);
    }

    /**
     * @brief Method to update the flooor state.
     * @param pressStatus Button press status.
     */
    @Override
    public void setFloorState(int pressStatus) {
        mHvacServiceInterfaceManager.setRearModePressStatus(HvacServiceInterfaceConstants
                .FeatureKind.REAR_MODE_FLOOR, pressStatus);
    }

    /**
     * @brief Method to get availability state.
     */
    @Override
    public void getAvailabilityForAnim() {
        boolean leftTempAvailability = mRearLeftTempControl.getAvailability();
        boolean rightTempAvailability = mRearRightTempControl.getAvailability();
        boolean mRearZoneTempAvailability = mRearZoneTemperature.getAvailability();
        mClimateRearModelNotifier.onAvailabilityReceived(leftTempAvailability, rightTempAvailability,
                mRearZoneTempAvailability);
    }

    /**
     * @breif Method to check the rear auto mode is active or not.
     */
    @Override
    public int getRearHvacPowerStatus() {
        return HvacServiceInterfaceManager.getInstance().getRearClimatePowerStatus();
    }

    /**
     * @biref Method to get the current blower speed.
     * @return Current status.
     */
    @Override
    public int getRearBlowerSpeed() {
        return HvacServiceInterfaceManager.getInstance().getRearBlowerSpeed();
    }

    /**
     * @breif Method to enable airflow auto mode.
     */
    @Override
    public void updateRearAirFlowAutoMode() {
        HvacServiceInterfaceManager.getInstance().updateRearAirflowAuto();
    }

    /**
     * @breif Method to disable airflow auto mode.
     */
    @Override
    public void disableRearAirFlowAutoMode() {
        HvacServiceInterfaceManager.getInstance().disableRearAirFlowAutoMode();
    }

    /**
     * @brief Interface to notify select in Left Temperature.
     * @param progress Current progress
     */
    @Override
    public void onLeftTempStatusChange(int progress) {
        entryLog();
        try {
            TemperatureValue value = mUtil.getSelectTemp(progress);
            log(Log.INFO, TAG, "onLeftTempStatusChange" + progress);
            mLogUtility.info(Constants.LOG_CLIMATE_ON_LEFT_TEMP_STATUS,
                    " Progress " + progress);
            if (mUtil.isPnetArchitecture()) {
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_ZONE_TEMPERATURE, HvacServiceInterfaceConstants
                        .FeatureKind.REAR_PROGRESS_STATUS_TEMP, progress, value);
            } else {
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_LEFT_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.REAR_PROGRESS_STATUS_TEMP, progress, value);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.error(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_INC, e.getMessage());
        }
        exitLog();
    }

    /**
     * @brief Interface to notify select in Right Temperature.
     * @param progress Current progress
     */
    @Override
    public void onRightTempStatusChange(int progress) {
        try {
            mLogUtility.info(Constants.LOG_CLIMATE_ON_RIGHT_TEMP_STATUS);
            TemperatureValue value = mUtil.getSelectTemp(progress);
            mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_RIGHT_TEMP_CTRL, HvacServiceInterfaceConstants
                    .FeatureKind.REAR_PROGRESS_STATUS_TEMP, progress, value);
        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_DEC, e.getMessage());
        }
    }

    /**
     * @brief Method on update the stop observing the observer.
     */
    @Override
    public void stopObserver() {
        mRearHvacPower.unRegisterObserver(this);
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.unRegisterObserver(this);
            }
        }
    }

    /**
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_BILVL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(Constants.CLIMATE_REAR_STATUS_UPDATE_COMPLETED));
        return mFeatureList;
    }

    /**
     * @brief Method called when service notify a property change
     * @param propertyType ClimateProperty Type
     * @param status value
     */
    @Override
    public void notifyPropertyChange(int propertyType, int status) {
        Bundle bundle = new Bundle();
        bundle.putInt(KEY_PROPERTY_TYPE, propertyType);
        bundle.putInt(KEY_STATUS, status);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_REAR_NOTIFY_PROPERTY_CHANGED,
                    " PropertyType " + propertyType + " status " + status);

        } else {
            TraceLog.log(Log.WARN, TAG, "notifyPropertyChange: Handler is null");
        }
    }
}

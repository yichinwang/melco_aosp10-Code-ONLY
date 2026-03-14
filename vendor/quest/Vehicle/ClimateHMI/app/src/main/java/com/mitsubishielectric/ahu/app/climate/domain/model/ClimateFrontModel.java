/**
 * @file ClimateFrontModel.java
 * @brief ClimateFrontModel provides data for front fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth.K.R
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This Class provides implementation details of Climate Front Model Class.
 *        This Class implements the functions of Climate Front Model Class.
 */
public class ClimateFrontModel implements IClimatePropertyObserver,
        IClimateFrontModelInterface {

    /**
     * Instance of HvacServiceInterfaceManager.
     */
    private HvacServiceInterfaceManager mHvacServiceInterfaceManager =
           HvacServiceInterfaceManager.getInstance();

    /**
     * Handler instance for climate front model.
     */
    private ClimateFrontModelHandler mHandler;

    /**
     * Driver temp.
     */
    private ClimateProperty mHvacPower;

    /**
     * Driver temp.
     */
    private ClimateProperty mDriverTemperature;

    /**
     *  Passenger temp.
     */
    private ClimateProperty mPassengerTemperature;

    /**
     * TriMode Availability.
     */
    private ClimateProperty mTriModeAvailability;

    /**
     * TriMode Availability.
     */
    private ClimateProperty mAlternateTriModeAvailability;

    /**
     * Airflow Availability.
     */
    private ClimateProperty mAirflowModeAvailability;

    /**
     * Util instance.
     */
    private IUtil mUtil;

    /**
     * Instance of IClimateFrontModelNotify.
     */
    private IClimateFrontModelNotify mClimateFrontModelNotify;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * @brief Constructor of ClimateFrontModel Class.
     */
    public ClimateFrontModel() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mUtil = Util.getInstance();
        mHandler = new ClimateFrontModelHandler();
        mFeatureListData = createFeatureList();

        mHvacPower = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        mDriverTemperature = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
        mPassengerTemperature = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
        mTriModeAvailability = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
        mAlternateTriModeAvailability = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FEATURE_ALTERNATE_TRI_MODE);
        mAirflowModeAvailability = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE);
    }

    /**
     * @brief Method to register observer.
     */
    @Override
    public void startObserving() {
        mHvacPower.registerObserver(this);
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.registerObserver(this);
            }
        }
    }

    /**
     * @brief Method to unregister observer.
     */
    @Override
    public void stopObserving() {
        mHvacPower.unRegisterObserver(this);
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.unRegisterObserver(this);
            }
        }
    }

    /**
     * @brief Method to get value of Climate property.
     * @param presenterListener : Presenter class listener.
     */
    @Override
    public void addPresenterListener(IClimateFrontModelNotify presenterListener) {
        mClimateFrontModelNotify = presenterListener;
        mHandler.enableListener(presenterListener);
    }

    /**
     * @brief Method to get value of Climate property.
     */
    @Override
    public void disableListener() {
        mHandler.disableListener();
        mClimateFrontModelNotify = null;
    }

    /**
     * @brief Method to get check whether ClimateProperty is supported.
     * @return isSupported: return ClimateProperty is supported or not.
     */
    @Override
    public int isPropertySupported(int propertyName) {
        int isSupported =  Constants.DEFAULT_INDEX_VALUE;
        for (int index = Constants.DEFAULT_INDEX_VALUE; index < mFeatureListData.size(); index++) {
            ClimateProperty property = mFeatureListData.get(index);
            if (property.getPropertyType() == propertyName) {
                isSupported = 1;
            }
        }
        return isSupported;
    }

    /**
     * @brief Method to get supported properties.
     * @return propertyList: List of properties.
     */
    @Override
    public List<ClimateProperty> getSupportedProperties() {
        List<ClimateProperty> featureListData = mFeatureListData;
        return featureListData;
    }

    /**
     * @brief Method will send a command to service to toggle SYNC.
     *//**
     * @brief Method to collect the current state of all the property and
     *        update in the hmi.
     */
    @Override
    public void toggleSync(int pressStatus) {
        mHvacServiceInterfaceManager.updateSyncStatus(
                HvacServiceInterfaceConstants.FeatureKind.SYNC, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle AC.
     * @param pressStatus button press status.
     */
    @Override
    public void toggleAc(int pressStatus) {
        mHvacServiceInterfaceManager.setAirCondPressStatus(
                HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle RECIRCULATION.
     */
    @Override
    public void toggleRecirculation(int pressStatus) {
        mHvacServiceInterfaceManager.setRecirculationPressStatus(
                HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle MAX AC.
     * @param pressStatus Button press status.
     */
    @Override
    public void toggleMaxAc(int pressStatus) {
        mHvacServiceInterfaceManager.setAirCondPressStatus(
                HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle MAX DEFOGGER.
     */
    @Override
    public void toggleMaxDefrost(int pressStatus) {
        mHvacServiceInterfaceManager.updateDeforest(HvacServiceInterfaceConstants
                .FeatureKind.MAX_DEFROST, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle FRONT DEFOGGER.
     */
    @Override
    public void toggleFrontDefrost(int pressStatus) {
        mHvacServiceInterfaceManager.updateDeforest(
                HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle REAR DEFOGGER.
     */
    @Override
    public void toggleRearDefrost(int pressStatus) {
        mHvacServiceInterfaceManager.updateDeforest(HvacServiceInterfaceConstants
                .FeatureKind.REAR_DEFROST, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle AUTO.
     */
    @Override
    public void toggleFrontAuto(int pressStatus) {
        mHvacServiceInterfaceManager.updateAuto(HvacServiceInterfaceConstants
                .FeatureKind.FRONT_AUTO_TEMPERATURE, pressStatus);
    }


    /**
     * @brief Method will send a command to service to toggle CLIMATE POWER.
     */
    @Override
    public void toggleClimateStatus(int pressStatus) {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_TOGGLE_CLIMATE_STATUS, pressStatus);
        mHvacServiceInterfaceManager.toggleClimatePower(HvacServiceInterfaceConstants
                .FeatureKind.HVAC_POWER, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method will send a command to service to INCREMENT LEFT TEMPERATURE.
     */
    @Override
    public void incrementLeftTemperature(int pressStatus) {
        TraceLog.log(Log.INFO, TAG, "incrementLeftTemperature Press Status " + pressStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_INCREMENT_LEFT_TEMP_STATUS, pressStatus);
        try {
            if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                TemperatureValue value = mUtil.getIncreaseTemp(mDriverTemperature);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_INCREASE, pressStatus, value);
            } else {
                TemperatureValue value = mUtil.getIncreaseTemp(mPassengerTemperature);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_INCREASE, pressStatus, value);
            }
        } catch (OutOfRangeException e) {
            TraceLog.log(Log.WARN, TAG, "incrementLeftTemperature Ex " + e.getMessage());
            mLogUtility.error(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_INC, e.getMessage());
        }
    }

    /**
     * @brief Method will send a command to service to toggle DECREMENT LEFT TEMPERATURE.
     */
    @Override
    public void decrementLeftTemperature(int pressStatus) {
        TraceLog.log(Log.INFO, TAG, "decrementLeftTemperature Press Status " + pressStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_DECREMENT_LEFT_TEMP_STATUS, pressStatus);
        try {
            if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                TemperatureValue value = mUtil.getPrevTempValue(mDriverTemperature);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_DECREASE, pressStatus, value);
            } else {
                TemperatureValue value = mUtil.getPrevTempValue(mPassengerTemperature);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_DECREASE, pressStatus, value);
            }
        } catch (OutOfRangeException e) {
            TraceLog.log(Log.WARN, TAG, "decrementLeftTemperature Ex " + e.getMessage());
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_DEC, e.getMessage());
        }
    }

    /**
     * @brief Method will send a command to service to INCREMENT RIGHT TEMPERATURE.
     */
    @Override
    public void incrementRightTemperature(int pressStatus) {
        TraceLog.log(Log.INFO, TAG, "incrementRightTemperature Press Status " + pressStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_INCREMENT_RIGHT_TEMP_STATUS, pressStatus);
        try {
            if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                TemperatureValue value = mUtil.getIncreaseTemp(mPassengerTemperature);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_INCREASE, pressStatus, value);
            } else {
                TemperatureValue value = mUtil.getIncreaseTemp(mDriverTemperature);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_INCREASE, pressStatus, value);
            }
        } catch (OutOfRangeException e) {
            TraceLog.log(Log.WARN, TAG, "incrementRightTemperature Ex " + e.getMessage());
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_INC, e.getMessage());
        }
    }

    /**
     * @brief Method will send a command to service to DECREMENT RIGHT TEMPERATURE.
     */
    @Override
    public void decrementRightTemperature(int pressStatus) {
        TraceLog.log(Log.INFO, TAG, "decrementRightTemperature Press Status " + pressStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_DECREMENT_RIGHT_TEMP_STATUS, pressStatus);
        try {
            if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                TemperatureValue value = mUtil.getPrevTempValue(mPassengerTemperature);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_DECREASE, pressStatus, value);
            } else {
                TemperatureValue value = mUtil.getPrevTempValue(mDriverTemperature);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_DECREASE, pressStatus, value);
            }
        } catch (OutOfRangeException e) {
            TraceLog.log(Log.WARN, TAG, "decrementRightTemperature Ex " + e.getMessage());
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_DEC, e.getMessage());
        }
    }

    /**
     * @brief Interface to notify select in Left Temperature.
     */
    @Override
    public void selectLeftTemperature(int progress) {
        try {
            if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                TemperatureValue value = mUtil.getSelectTemp(progress);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_SELECT, progress, value);
            } else {
                TemperatureValue value = mUtil.getSelectTemp(progress);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_SELECT, progress, value);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.error(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_INC, e.getMessage());
        }
    }

    /**
     * @brief Interface to notify select in Right Temperature.
     */
    @Override
    public void selectRightTemperature(int progress) {
        try {
            if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                TemperatureValue value = mUtil.getSelectTemp(progress);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_SELECT, progress, value);
            } else {
                TemperatureValue value = mUtil.getSelectTemp(progress);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_SELECT, progress, value);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_DEC, e.getMessage());
        }
    }

    /**
     * @brief Method will send a command to service to SET FAN SPEED.
     * @param buttonType Operation button type.
     * @param speed  Updated fan speed.
     */
    @Override
    public void setBlowerSpeed(int buttonType, int speed, int pressStatus) {
        mHvacServiceInterfaceManager.setBlowerSpeed(HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_BLOWER_SELECT, buttonType, speed, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle FAN MODE TO WINDSHIELD.
     */
    @Override
    public void toggleAirFlowWindshield(int pressStatus) {
        if (mAlternateTriModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_WINDSHIELD, pressStatus);
        } else if (mTriModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD, pressStatus);
        } else if (mAirflowModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_WINDSHIELD, pressStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "INVALID ");
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_AIRFLOW_MODE);
        }

    }

    /**
     * @brief Method will send a command to service to toggle FAN MODE TO Panel.
     */
    @Override
    public void toggleAirFlowPanel(int pressStatus) {
        if (mAlternateTriModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL, pressStatus);
        } else if (mTriModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL, pressStatus);
        } else if (mAirflowModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL, pressStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "INVALID ");
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_AIRFLOW_MODE);
        }
    }

    /**
     * @brief Method will send a command to service to toggle FAN MODE TO Feet.
     */
    @Override
    public void toggleAirFlowFloor(int pressStatus) {
        if (mAlternateTriModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_FLOOR, pressStatus);
        } else if (mTriModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR, pressStatus);
        } else if (mAirflowModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_FLOOR, pressStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "INVALID ");
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_AIRFLOW_MODE);
        }
    }

    /**
     * @brief Method will send a command to service to toggle FAN MODE TO Panel/feet.
     */
    @Override
    public void toggleAirFlowPanelFloor(int pressStatus) {
        if (mAirflowModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI, pressStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "INVALID ");
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_AIRFLOW_MODE);
        }
    }

    /**
     * @brief Method will send a command to service to toggle FAN MODE TO Windshield/feet.
     */
    @Override
    public void toggleAirFlowWindshieldFloor(int pressStatus) {
        if (mAirflowModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX, pressStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "INVALID ");
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_AIRFLOW_MODE);
        }
    }

    /**
     * @brief Method to update initial state.
     */
    @Override
    public void updateInitialState() {
        TraceLog.log(Log.INFO, TAG, "Collecting all the details of the climate property");
        mHvacServiceInterfaceManager.updatePropertyDetails(mFeatureListData);
    }

    /**
     * @brief Method to get the front blower speed.
     * @return current front blower speed.
     */
    @Override
    public int getFrontBlowerSpeed() {
        return mHvacServiceInterfaceManager.getFrontBlowerSpeed();
    }

    /**
     * @brief Method to get the front power status.
     * @return Status value.
     */
    @Override
    public int getFrontHvacPowerStatus() {
        return mHvacServiceInterfaceManager.getFrontClimatePowerStatus();
    }

    /**
     * @brief Method to get the last saved front power status.
     * @return Status value.
     */
    public int getLastSavedPowerStatus() {
        return ClimatePropertyPool.getInstance()
                    .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER).getData();
    }

    /**
     * @brief Method to check the availability of temp state.
     */
    @Override
    public void getAvailabilityForAnim() {
        boolean leftTempAvailability;
        boolean rightTempAvailability;
        if (Util.getInstance().getDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
            leftTempAvailability = mDriverTemperature.getAvailability();
            rightTempAvailability = mPassengerTemperature.getAvailability();
        } else {
            leftTempAvailability = mPassengerTemperature.getAvailability();
            rightTempAvailability = mDriverTemperature.getAvailability();
        }

        if (mClimateFrontModelNotify != null) {
            mClimateFrontModelNotify.onAvailabilityReceived(leftTempAvailability, rightTempAvailability);
        }
    }

    /**
     * @breif Method to enable airflow auto mode.
     */
    @Override
    public void updateAirFlowAutoMode() {
        mHvacServiceInterfaceManager.updateAirflowAuto();
    }

    /**
     * @breif Method to disable airflow auto mode.
     */
    @Override
    public void disableAirFlowAutoMode() {
        mHvacServiceInterfaceManager.disableAirflowAutoMode();
    }

    /**
     * @brief Method called when service notify a property change
     * @param propertyType ClimateProperty Type
     * @param status value
     */
    @Override
    public void notifyPropertyChange(int propertyType, int status) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(KEY_PROPERTY_TYPE, propertyType);
        bundle.putInt(KEY_STATUS, status);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyPropertyChange: Handler NULL");
            mLogUtility.debug(Constants.LOG_CLIMATE_HMI_FRONT_MODEL_PROPERTY_CHANGE,
                    "notifyPropertyChange: Handler NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify select in Left Temperature.
     * @param progress Current progress
     */
    @Override
    public void onLeftTempStatusChange(int progress) {
        try {
            if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                TemperatureValue value = mUtil.getSelectTemp(progress);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_PROGRESS_STATUS_TEMP, progress, value);
            } else {
                TemperatureValue value = mUtil.getSelectTemp(progress);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_PROGRESS_STATUS_TEMP, progress, value);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.error(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_INC, e.getMessage());
        }
    }

    /**
     * @brief Interface to notify select in Right Temperature.
     * @param progress Current progress
     */
    @Override
    public void onRightTempStatusChange(int progress) {
        try {
            if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                TemperatureValue value = mUtil.getSelectTemp(progress);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_PROGRESS_STATUS_TEMP, progress, value);
            } else {
                TemperatureValue value = mUtil.getSelectTemp(progress);
                mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_PROGRESS_STATUS_TEMP, progress, value);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_DEC, e.getMessage());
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
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.SYNC));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(Constants.CLIMATE_FRONT_STATUS_UPDATE_COMPLETED));
        return mFeatureList;
    }
}
/**
 * @file       ClimateWidgetDetailsModel.java
 * @brief      ClimateWidgetDetailsModel model class to provide the data details from the climate
 *             service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
 * @brief Model class for the ClimateWidgetDetails to handel the climate status change.
 */
public class ClimateWidgetDetailsModel implements IClimateWidgetDetailsModel, IClimatePropertyObserver {

    /**
     * Constant for  sync button pressed delay
     */
    private static final int PRESS_DELAY = 20;

    /**
     * Instance to handle message.
     */
    private Handler mMessageHandler;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the re-feature list.
     */
    private ArrayList<ClimateProperty> mReUpdateListData;

    /**
     * TriMode Availability.
     */
    private ClimateProperty mTriModeAvailability;

    /**
     * Airflow Availability.
     */
    private ClimateProperty mAirflowModeAvailability;

    /**
     * TriMode Availability.
     */
    private ClimateProperty mDriverTemperature;

    /**
     * Airflow Availability.
     */
    private ClimateProperty mPassengerTemperature;

    /**
     * Airflow Availability.
     */
    private ClimateProperty mHvacPowerProperty;

    /**
     * Hvac service manger
     */
    private HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Hvac service manger
     */
    private IUtil mUtil;

    /**
     * Instance of log utility.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Handler
     */
    private Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * TriMode Availability.
     */
    private ClimateProperty mAlternateTriModeAvailability;

    /**
     * @brief Default constructor */
    public ClimateWidgetDetailsModel() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        mUtil = Util.getInstance();
        mFeatureListData = createFeatureList();
        mTriModeAvailability = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
        mAirflowModeAvailability = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE);
        mAlternateTriModeAvailability = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FEATURE_ALTERNATE_TRI_MODE);
        mDriverTemperature = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
        mPassengerTemperature = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
        mHvacPowerProperty = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
    }

    /**
     * @brief Method to add the notifier listener.
     * @param notifier For notifying the data change.
     */
    @Override
    public void addNotifierListener(IClimateWidgetDetailsModelNotifier notifier) {
        mMessageHandler = new ClimateWidgetMessageHandler(notifier);
    }

    /**
     * @brief Method to check the availability.
     */
    @Override
    public void checkAvailability() {
        mHvacServiceInterfaceManager.updatePropertyDetails(mFeatureListData);
    }

    /**
     * @brief Method to check the availability.
     */
    @Override
    public void reUpdateDetails() {
        if (mReUpdateListData == null) {
            mLogUtility.info(Constants.LOG_WIDGET_REUPDATE_DETAILS_CALLED);
            mReUpdateListData = reUpdateFeatureList();
        }
        mHvacServiceInterfaceManager.updatePropertyDetails(mReUpdateListData);
    }

    /**
     * @brief Method to register observer.
     */
    @Override
    public void registerObserver() {
        mHvacPowerProperty.registerObserver(this);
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
    public void unRegisterObserver() {
        mHvacPowerProperty.unRegisterObserver(this);
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.unRegisterObserver(this);
            }
        }
    }

    /**
     * @brief Interface to notify toggle on Sync.
     */
    @Override
    public void toggleSync() {
        mHvacServiceInterfaceManager.updateSyncStatus(
                HvacServiceInterfaceConstants.FeatureKind.SYNC, HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                mHvacServiceInterfaceManager.updateSyncStatus(
                    HvacServiceInterfaceConstants.FeatureKind.SYNC,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }
        }, PRESS_DELAY);
    }

    /**
     * @brief Interface to notify toggle on Max Ac.
     */
    @Override
    public void toggleMaxAc() {
        mHvacServiceInterfaceManager.setAirCondPressStatus(
                HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                mHvacServiceInterfaceManager.setAirCondPressStatus(
                        HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }
        }, PRESS_DELAY);
    }

    /**
     * @brief Interface to notify toggle on AutoButton.
     */
    @Override
    public void toggleAutoButton() {
        mHvacServiceInterfaceManager.updateAuto(HvacServiceInterfaceConstants
                .FeatureKind.FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                mHvacServiceInterfaceManager.updateAuto(HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }
        }, PRESS_DELAY);
    }

    /**
     * @brief Interface to notify toggle on Airflow windshield.
     */
    @Override
    public void toggleAirFlowWindshield() {
        setAirflowWindshieldChanged(HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                setAirflowWindshieldChanged(HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }
        }, PRESS_DELAY);
    }

    /**
     * @brief Interface to notify toggle on Airflow panel.
     */
    @Override
    public void toggleAirFlowPanel() {
        setAirFlowPanelViewChanged(HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                setAirFlowPanelViewChanged(HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }
        }, PRESS_DELAY);
    }

    /**
     * @brief Interface to notify toggle on airflow floor.
     */
    @Override
    public void toggleAirFlowFloor() {
        setAirFlowFloorViewChanged(HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                setAirFlowFloorViewChanged(HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }
        }, PRESS_DELAY);
    }

    /**
     * @brief Method will send a command to service to toggle FAN MODE TO Panel/feet.
     */
    @Override
    public void toggleAirFlowPanelFloor() {
        if (mAirflowModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI, HvacServiceInterfaceConstants.PressStatus.PRESSED);
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                            .FeatureKind.AIR_FLOW_MODE_BILVI, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
                }
            }, PRESS_DELAY);
        } else {
            TraceLog.log(Log.INFO, TAG, "INVALID ");
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_AIRFLOW_MODE);
        }
    }

    /**
     * @brief Method will send a command to service to toggle FAN MODE TO Windshield/feet.
     */
    @Override
    public void toggleAirFlowWindshieldFloor() {
        if (mAirflowModeAvailability.getAvailability()) {
            mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX, HvacServiceInterfaceConstants.PressStatus.PRESSED);
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mHvacServiceInterfaceManager.updateAirFlowMode(HvacServiceInterfaceConstants
                            .FeatureKind.AIR_FLOW_MODE_MIX, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
                }
            }, PRESS_DELAY);
        } else {
            TraceLog.log(Log.INFO, TAG, "INVALID ");
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_AIRFLOW_MODE);
        }
    }

    /**
     * @brief Interface to notify increment in Left Temperature.
     */
    @Override
    public void incrementLeftTemperature(int pressStatus) {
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
            mLogUtility.error(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_INC, e.getMessage());
        }
    }

    /**
     * @brief Method will send a command to service to toggle DECREMENT LEFT TEMPERATURE.
     */
    @Override
    public void decrementLeftTemperature(int pressStatus) {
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
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_LEFT_TEMP_DEC, e.getMessage());
        }
    }

    /**
     * @brief Method will send a command to service to INCREMENT RIGHT TEMPERATURE.
     */
    @Override
    public void incrementRightTemperature(int pressStatus) {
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
            mLogUtility.debug(Constants.LOG_CLIMATE_INVALID_RIGHT_TEMP_INC, e.getMessage());
        }
    }

    /**
     * @brief Method will send a command to service to DECREMENT RIGHT TEMPERATURE.
     */
    @Override
    public void decrementRightTemperature(int pressStatus) {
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
     * @breif Instnace of the left temp zone.
     * @return status.
     */
    @Override
    public int getLeftTemperatureZone() {
        int zone;
        if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
            zone = HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL;
        } else {
            zone = HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL;
        }
        return zone;
    }

    /**
     * @breif Instnace of the left temp zone.
     * @return status.
     */
    @Override
    public int getRightTemperatureZone() {
        int zone;
        if (Util.getInstance().getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
            zone = HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL;
        } else {
            zone = HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL;
        }
        return zone;
    }

    /**
     * @brief Interface to notify select in Left Temperature.
     * @param progress : Current progress.
     */
    @Override
    public void selectLeftStatusTemperature(int progress) {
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
     * @param progress : Current progress.
     */
    @Override
    public void selectRightStatusTemperature(int progress) {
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
     * @breif Method to enable airflow auto mode.
     */
    @Override
    public void updateAirFlowAutoMode() {
        mHvacServiceInterfaceManager.updateAirflowAuto();
    }

    /**
     * @breif Method to enable airflow auto mode.
     */
    @Override
    public void updateAirFlowManualMode() {
        mHvacServiceInterfaceManager.disableAirflowAutoMode();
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
     * @brief Method to get the current auto mode status.
     * @return status.
     */
    @Override
    public boolean isPowerModeAutoActive() {
        int powerStatus = mHvacServiceInterfaceManager.getFrontClimatePowerStatus();
        boolean isAuto;
        if (powerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || powerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
            isAuto = true;
        } else {
            isAuto = false;
        }
        return isAuto;
    }

    /**
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.SYNC));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE));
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
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(Constants.CLIMATE_FRONT_STATUS_UPDATE_COMPLETED));
        return mFeatureList;
    }

    /**
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> reUpdateFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.SYNC));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(Constants.CLIMATE_FRONT_STATUS_UPDATE_COMPLETED));
        return mFeatureList;
    }

    /**
     * @breif Interface for notify climate property chnage.
     * @param propertyType : Climate property type.
     * @param status : Climate property status.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int status) {
        Bundle bundle = new Bundle();
        bundle.putInt(KEY_PROPERTY_TYPE, propertyType);
        bundle.putInt(KEY_STATUS, status);

        Message msg = new Message();
        msg.setData(bundle);

        if (mMessageHandler != null) {
            mMessageHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyPropertyChange: Handler NULL");
        }
    }

    /**
     * @breif method to notify toggle on airflow floor.
     * @param pressStatus Button press status.
     */
    private void setAirFlowFloorViewChanged(int pressStatus) {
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
     * @breif method to notify toggle on Airflow windshield.
     * @param pressStatus Button press status.
     */
    private void setAirflowWindshieldChanged(int pressStatus) {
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
     * @breif method to notify toggle on Airflow panel.
     * @param pressStatus Button press status.
     */
    private void setAirFlowPanelViewChanged(int pressStatus) {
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
     * @brief Method to update Climate screen visibility.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    @Override
    public void updateWidgetVisibilityChanged(boolean isVisible) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, Constants.TAG, "Climate updateWidgetVisibilityChanged " + isVisible);
        HvacServiceInterfaceManager.getInstance().setClimateWidgetVisibility(isVisible);
        TraceLog.exitLog();
    }
}

/**
 * @file HvacServiceInitialState.java
 * @brief HvacServiceInitialState class to collect all the initial state of the all attribute.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacSubfunction;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceInterface;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @breif Class to collect all the initial data.
 */
public class HvacServiceInitialState implements  IHvacServiceInitialState {

    /**
     * Class instance.
     */
    private static final HvacServiceInitialState HVAC_SERVICE_INITIAL_STATE =
            new HvacServiceInitialState();

    /**
     * Variable to store the instance of the IHvacServiceInterface.
     */
    private IHvacServiceInterface mHvacServiceInterface;

    /**
     * Instance of Util.
     */
    private IUtil mUtil = Util.getInstance();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Default constructor.
     */
    private HvacServiceInitialState() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif Class to get the instance of the class.
     * @return Instance of the class.
     */
    public static HvacServiceInitialState getInstance() {
        return HVAC_SERVICE_INITIAL_STATE;
    }

    /**
     * @breif Method to set the hvac interface.
     * @param mHvacInstance Interface instance.
     */
    public void setHvacServiceInterface(IHvacServiceInterface mHvacInstance) {
        entryLog();
        mHvacServiceInterface = mHvacInstance;
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the all feature initial state.*/
    @Override
    public void updateAvailabilityState() throws RemoteException {
        if (mHvacServiceInterface != null) {
            List<HvacSubfunction> mAvailableList = mHvacServiceInterface.getAvailabilityHVACSubfunction();
            for (HvacSubfunction item : mAvailableList) {
                ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                        .getObservable(item.getFunctionType());
                if (climateProperty != null) {
                    climateProperty.setAvailability(item.getAvailabilityStatus());
                }
            }

            /*
             * Updating local data update.*/
            mLoggerInstance.info(Constants.LOG_HVACINITIAL_UPDATEAVAILABILITY_CALLED);
            TraceLog.log(Log.INFO, TAG, " updateAvailabilityState > updateModeAvailability");
            updateAirflowModeAvailability();
            ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                    .getObservable(Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED);
            climateProperty.setAvailability(true);

            /*
             * Updating completed*/
            updateCurrentState(climateProperty);
        } else {
            TraceLog.log(TAG, "Service interface instance is not initialize.");
        }
    }

    @Override
    public void updateCurrentStatus(List<ClimateProperty> propertyList) throws RemoteException {
        if (propertyList != null) {
            for (ClimateProperty property : propertyList) {
                if (property != null) {
                    updateCurrentState(property);
                }
            }
        } else {
            TraceLog.log(TAG, "Given property list is Null");
        }
    }

    /**
     * @breif Method to collect the current state of the given property.
     * @param property Current property.
     */
    private void updateCurrentState(ClimateProperty property) throws RemoteException {
        entryLog();
        int featureId = property.getPropertyType();
        boolean isAvailable = property.getAvailability();
        int status;
        TraceLog.log(Log.INFO, TAG, ">>> updateCurrentState ."
                + " Feature id : " + featureId + "Status : " + isAvailable);
        mLoggerInstance.info(Constants.LOG_HVACINITIAL_UPDATECURRENT_STATE, " Feature id : "
                + featureId + "Status : " + isAvailable);
        switch (featureId) {

            case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
                if (isAvailable) {
                    status = mHvacServiceInterface.getAirCondStatus(HvacServiceInterfaceConstants
                            .FeatureKind.AIR_CONDITION);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                if (isAvailable) {
                    status = mHvacServiceInterface.getAirCondStatus(HvacServiceInterfaceConstants
                            .FeatureKind.MAX_AIR_CONDITION);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                if (isAvailable) {
                    status = mHvacServiceInterface.getAutoTempContStatus(HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_AUTO_TEMPERATURE);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                if (isAvailable) {
                    status = mHvacServiceInterface.getAutoTempContStatus(
                            HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE:
                if (isAvailable) {
                    status = mHvacServiceInterface.getTriModeStatus();
                    updateTriModeStatus(mHvacServiceInterface.getTriModeStatus());
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                if (isAvailable) {
                    status = mHvacServiceInterface.getAirflowModeStatus();
                    updateAirFlowModeStatus(mHvacServiceInterface.getAirflowModeStatus());
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                if (isAvailable) {
                    status = mHvacServiceInterface.getRecirculationStatus();
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.SYNC:

                if (isAvailable) {
                    status = mHvacServiceInterface.getSyncStatus();
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                if (isAvailable) {
                    status = mHvacServiceInterface.getDefrostStatus(HvacServiceInterfaceConstants
                            .FeatureKind.MAX_DEFROST);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:

                if (isAvailable) {
                    status = mHvacServiceInterface.getDefrostStatus(HvacServiceInterfaceConstants
                            .FeatureKind.REAR_DEFROST);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                if (isAvailable) {
                    status = mHvacServiceInterface.getDefrostStatus(HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_DEFROST);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL:
                if (isAvailable) {
                    status = mHvacServiceInterface.getBlowerFanSpeed(HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_BLOWER_CONTROL);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL:
                if (isAvailable) {
                    TemperatureValue mTemperatureValue =
                            mHvacServiceInterface.getTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.DRIVER_TEMP_CTRL);
                    status = Util.getInstance().getTempIndex(featureId, mTemperatureValue);
                    if (mTemperatureValue != null) {
                        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                                .FeatureKind.VALID_DRV_TEMP).setData(mTemperatureValue.getValidTemp(), true);
                    }

                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL:
                if (isAvailable) {
                    TemperatureValue mTemperatureValue =
                            mHvacServiceInterface.getTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.PASS_TEMP_CTRL);
                    if (mTemperatureValue != null) {
                        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                                .FeatureKind.VALID_PSG_TEMP).setData(mTemperatureValue.getValidTemp(), true);
                    }

                    status = Util.getInstance().getTempIndex(featureId, mTemperatureValue);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT:
                if (mHvacServiceInterface != null) {
                    status = mHvacServiceInterface.getTempUnit();
                } else {
                    status = HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC:

                if (isAvailable) {
                    status = mHvacServiceInterface.getSyncStatus();
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:

                if (isAvailable) {
                    status = mHvacServiceInterface.getRearLockStatus();
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
                if (isAvailable) {
                    status = mHvacServiceInterface.getHvacPowerStatus(HvacServiceInterfaceConstants
                            .FeatureKind.REAR_HVAC_POWER);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL:

                if (isAvailable) {
                    status = mHvacServiceInterface.getBlowerFanSpeed(HvacServiceInterfaceConstants
                            .FeatureKind.REAR_BLOWER_CONTROL);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE:
                if (isAvailable) {
                    status = mHvacServiceInterface.getRearModeStatus();
                    updateRearModeStatus(mHvacServiceInterface.getRearModeStatus(), false);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL:

                if (isAvailable) {
                    TemperatureValue mTemperatureRearValue =
                            mHvacServiceInterface.getTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.REAR_LEFT_TEMP_CTRL);
                    if (mTemperatureRearValue != null) {
                        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                                .FeatureKind.VALID_REAR_LEFT_TEMP).setData(mTemperatureRearValue.getValidTemp(), true);
                    }

                    status = Util.getInstance().getTempIndex(featureId, mTemperatureRearValue);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL:
                if (isAvailable) {
                    TemperatureValue mTemperatureRearValue =
                            mHvacServiceInterface.getTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.REAR_RIGHT_TEMP_CTRL);
                    if (mTemperatureRearValue != null) {
                        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                                .FeatureKind.VALID_REAR_RIGHT_TEMP).setData(mTemperatureRearValue.getValidTemp(), true);
                    }


                    status = Util.getInstance().getTempIndex(featureId, mTemperatureRearValue);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE:
                if (isAvailable) {
                    TemperatureValue mTemperatureRearValue =
                            mHvacServiceInterface.getTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.REAR_ZONE_TEMPERATURE);
                    if (mTemperatureRearValue != null) {
                        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                                .FeatureKind.VALID_REAR_LEFT_TEMP).setData(mTemperatureRearValue.getValidTemp(), true);
                    }

                    status = Util.getInstance().getTempIndex(featureId, mTemperatureRearValue);
                    TraceLog.log(Log.INFO, TAG, "RearZoneTemp" + mTemperatureRearValue + "Status" + status);
                    mLoggerInstance.info(Constants.LOG_HVACINITIAL_UPDATECURRENT_STATE, " RearZoneTemp : "
                            + mTemperatureRearValue + "Status : " + status);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                if (isAvailable) {
                    status = mHvacServiceInterface.getHvacPowerStatus(HvacServiceInterfaceConstants
                            .FeatureKind.HVAC_POWER);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS:
                if (isAvailable) {
                    status = mHvacServiceInterface.getHvacPowerStatus(HvacServiceInterfaceConstants
                            .FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS);
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.ALTERNATE_REAR_BLOWER_STATUS:
                if (isAvailable) {
                    status = Constants.FEATURE_AVAILABLE;
                } else {
                    status = Constants.FEATURE_NOT_AVAILABLE;
                }
                property.setData(status);
                TraceLog.log(Log.INFO, TAG, ">>> ALTERNATE_REAR_BLOWER_STATUS ."
                        + " Feature id : " + featureId + "Feature Status : " + status);
                mLoggerInstance.info(Constants.LOG_HVACINITIAL_UPDATECURRENT_STATE,
                        " ALTERNATE_REAR_BLOWER_STATUS Feature id : " + featureId + "Feature Status : " + status);
                break;
            case Constants.CLIMATE_FRONT_STATUS_UPDATE_COMPLETED:
                property.setData(Constants.FEATURE_UPDATE_COMPLETED);
                break;

            case Constants.CLIMATE_REAR_STATUS_UPDATE_COMPLETED:
                property.setData(Constants.FEATURE_UPDATE_COMPLETED);
                break;

            case Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED:
                property.setData(Constants.FEATURE_UPDATE_COMPLETED);
                break;

            default:
                TraceLog.log(Log.WARN, TAG, ">>> Observer Not Supported ."
                        + " FEature id : " + featureId + "Status : " + isAvailable);
                break;
        }
        exitLog();
    }

    /**
     * @brief Method is to get the rear mode status.
     * @param rearModeStatus value of the status.
     */
    private void updateRearModeStatus(int rearModeStatus, boolean isFromDisabledState) {
        if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.FLR_MD) {
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_PANEL).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_FLOOR).setData(Constants.ButtonStatus.STATUS_ON,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_BILVL).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
        } else if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.PNL_MD) {

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_FLOOR).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_PANEL).setData(Constants.ButtonStatus.STATUS_ON,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.REAR_MODE_BILVL).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
        } else if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.BI_LVL_MD) {
            if (mUtil.isPnetArchitecture()) {
                ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_MODE_FLOOR).setData(Constants.ButtonStatus.STATUS_OFF,
                        true);
                ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_MODE_PANEL).setData(Constants.ButtonStatus.STATUS_OFF,
                        true);
                ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_MODE_BILVL).setData(Constants.ButtonStatus.STATUS_ON,
                        true);
            } else {
                if (isFromDisabledState) {
                    ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                           .FeatureKind.REAR_MODE).setData(HvacServiceInterfaceConstants
                           .RearModeStatus.BI_LVL_MD, true);
                }
            }

        } else {
            TraceLog.log(Log.INFO, Constants.TAG,
                    rearModeStatus + "UnHandled Button status");
        }
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param airFlowModeStatus value of the status.
     */
    private void updateAirFlowModeStatus(int airFlowModeStatus) {
        entryLog();
        TraceLog.log(Log.INFO, Constants.TAG,
                airFlowModeStatus + " Airflow mode status" + airFlowModeStatus);
        mLoggerInstance.info(Constants.LOG_HVACINITIAL_UPDATE_AIRFLOW, airFlowModeStatus);
        if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.PANEL) {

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
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL).setData(Constants.ButtonStatus.STATUS_ON,
                    true);
        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.BILVI) {

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL).setData(Constants.ButtonStatus.STATUS_OFF,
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

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI).setData(Constants.ButtonStatus.STATUS_ON,
                    true);
        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.FLOOR) {

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_PANEL).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_BILVI).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX).setData(Constants.ButtonStatus.STATUS_OFF,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                        .FeatureKind.AIR_FLOW_MODE_WINDSHIELD).setData(Constants.ButtonStatus.STATUS_OFF,
                        true);

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_FLOOR).setData(Constants.ButtonStatus.STATUS_ON,
                    true);
        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.MIX) {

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
                        .FeatureKind.AIR_FLOW_MODE_WINDSHIELD).setData(Constants.ButtonStatus.STATUS_OFF,
                        true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE_MIX).setData(Constants.ButtonStatus.STATUS_ON,
                    true);

        } else if (airFlowModeStatus == HvacServiceInterfaceConstants.ModeStatus.DEFROST) {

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
                        .FeatureKind.AIR_FLOW_MODE_WINDSHIELD).setData(Constants.ButtonStatus.STATUS_ON,
                        true);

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
        exitLog();
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param triModeStatus value of the status.
     */
    private void updateTriModeStatus(int triModeStatus) {

        if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.PANEL) {
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL).setData(Constants.ButtonStatus
                    .STATUS_ON, true);

        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.BILVI) {

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
        }  else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.FLOOR) {

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.MIX) {
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD).setData(Constants.ButtonStatus
                    .STATUS_ON, true);

        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.DEFROST) {

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.HILVI) {

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR).setData(Constants.ButtonStatus
                    .STATUS_OFF, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
        } else if (triModeStatus == HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL) {

            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL).setData(Constants.ButtonStatus
                    .STATUS_ON, true);
        } else {
            TraceLog.log(Log.INFO, Constants.TAG,
                    triModeStatus + "UnHandled Button status");
        }
    }

    /**
     * @breif Method to update the air flow mode auto.
     */
    void updateAirFlowAuto() {
        boolean triModeAvailability = ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.TRI_MODE).getAvailability();
        if (triModeAvailability) {
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_WINDSHIELD).setData(HvacServiceInterfaceConstants.ModeStatus.SNA,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_PANEL).setData(HvacServiceInterfaceConstants.ModeStatus.SNA,
                    true);
            ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE_FLOOR).setData(HvacServiceInterfaceConstants.ModeStatus.SNA,
                    true);
        } else {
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
        }
    }

    /**
     * @breif Method to update the rear air flow mode auto.
     */
    void updateRearAirFlowAuto() {
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.REAR_MODE_FLOOR).setData(Constants.ButtonStatus.STATUS_OFF,
                true);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.REAR_MODE_PANEL).setData(Constants.ButtonStatus.STATUS_OFF,
                true);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.REAR_MODE_BILVL).setData(Constants.ButtonStatus.STATUS_OFF,
                true);
    }

    /**
     * @brief Method to update availability status of airflow mode.
     */
    private void updateAirflowModeAvailability() {
        entryLog();
        //Update airflow mode with respect to AIR_FLOW_MODE feature availability
        boolean airflowModeAvailability = ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE).getAvailability();
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE_PANEL).setAvailability(airflowModeAvailability);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE_BILVI).setAvailability(airflowModeAvailability);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE_FLOOR).setAvailability(airflowModeAvailability);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE_MIX).setAvailability(airflowModeAvailability);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE_WINDSHIELD).setAvailability(airflowModeAvailability);

        //Update airflow mode with respect to TRI_MODE feature availability
        boolean triModeAvailability = ClimatePropertyPool.getInstance().getObservable(
                HvacServiceInterfaceConstants.FeatureKind.TRI_MODE).getAvailability();
        TraceLog.log(Log.INFO, TAG, "triModeAvailability : " + triModeAvailability);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_HVAC_TRIP_MODE_AVAILABILITY, triModeAvailability);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.TRI_MODE_FLOOR).setAvailability(triModeAvailability);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.TRI_MODE_WINDSHIELD).setAvailability(triModeAvailability);
        ClimatePropertyPool.getInstance().getObservable(HvacServiceInterfaceConstants
                .FeatureKind.TRI_MODE_PANEL).setAvailability(triModeAvailability);
        exitLog();
    }

    /**
     * @breif Method to disable the air flow mode auto.
     */
    void disableAirFlowAuto(int status, boolean isTriMode) {
        entryLog();
        if (isTriMode) {
            updateTriModeStatus(status);
        } else {
            updateAirFlowModeStatus(status);
        }
        exitLog();
    }

    /**
     * @breif Method to disable rear the air flow mode auto.
     */
    void disableRearAirFlowAuto(int status) {
        updateRearModeStatus(status, true);
    }
}